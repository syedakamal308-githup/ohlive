const express = require('express');
const cors = require('cors');
const dotenv = require('dotenv');
const crypto = require('crypto');
const fs = require('fs');
const path = require('path');

// Load environment variables before any provider initialization
// Searches backend/.env, project root .env, or current working directory
dotenv.config({ path: path.join(__dirname, '.env') });
dotenv.config({ path: path.join(__dirname, '..', '.env') });
dotenv.config();

const app = express();
const PORT = parseInt(process.env.SMS_BACKEND_PORT || '5001', 10);

// Paths for persistence and uploads
const DATA_DIR = path.join(__dirname, 'data');
const USERS_FILE = path.join(DATA_DIR, 'users.json');
const UPLOADS_DIR = path.join(__dirname, 'uploads');
const AVATARS_DIR = path.join(UPLOADS_DIR, 'avatars');

// Ensure required persistent directories exist
fs.mkdirSync(DATA_DIR, { recursive: true });
fs.mkdirSync(AVATARS_DIR, { recursive: true });

app.use(cors());
// Allow larger payloads for Base64 profile avatar image uploads
app.use(express.json({ limit: '10mb' }));
// Serve profile avatar uploads publicly with immutable caching
app.use('/uploads', express.static(UPLOADS_DIR));

// In-memory rate limiting and session stores
const resendTimestamps = new Map(); // phoneNumber -> lastSendTimestampMs
const requestCounts = new Map();    // phoneNumber -> [timestamps]
const attemptCounts = new Map();    // phoneNumber -> failedAttemptsCount
const activeSessions = new Map();   // sessionToken -> { phoneNumber, userId, createdAt, expiresAt }

// --- Persistent User Database & Indexes (PRD Section 1 & 14) ---
const usersMap = new Map();         // userId -> UserRecord
const usernameIndex = new Map();    // lowercaseUsername -> userId
const phoneIndex = new Map();       // normalizedPhone -> userId

/**
 * Load users from disk into memory
 */
function loadUsersFromDisk() {
  try {
    if (fs.existsSync(USERS_FILE)) {
      const data = fs.readFileSync(USERS_FILE, 'utf8');
      const parsed = JSON.parse(data);
      if (Array.isArray(parsed.users)) {
        parsed.users.forEach((user) => {
          if (user && user.userId) {
            usersMap.set(user.userId, user);
            if (user.username) {
              usernameIndex.set(user.username.toLowerCase(), user.userId);
            }
            if (user.phoneNumber) {
              phoneIndex.set(user.phoneNumber, user.userId);
            }
          }
        });
        console.log(`[Database] Loaded ${usersMap.size} user records from persistent storage.`);
      }
    }
  } catch (err) {
    console.error('[Database] Error loading users from disk:', err);
  }
}

/**
 * Persist user database atomically to disk
 */
function saveUsersToDisk() {
  try {
    const list = Array.from(usersMap.values());
    const payload = JSON.stringify({ version: 1, updatedAt: Date.now(), users: list }, null, 2);
    const tmpFile = `${USERS_FILE}.tmp.${Date.now()}`;
    fs.writeFileSync(tmpFile, payload, 'utf8');
    fs.renameSync(tmpFile, USERS_FILE);
  } catch (err) {
    console.error('[Database] Failed to persist users to disk:', err);
  }
}

// Initial load
loadUsersFromDisk();

/**
 * Sweeper: marks users as OFFLINE if no heartbeat in 2 minutes
 */
setInterval(() => {
  const now = Date.now();
  let changed = false;
  for (const user of usersMap.values()) {
    if (user.onlineStatus === 'ONLINE' && now - (user.lastSeen || 0) > 2 * 60 * 1000) {
      user.onlineStatus = 'OFFLINE';
      changed = true;
    }
  }
  if (changed) {
    saveUsersToDisk();
  }
}, 60 * 1000);

/**
 * Format username to standardized @handle format
 */
function formatUsername(raw) {
  if (!raw) return '';
  const trimmed = raw.trim();
  const clean = trimmed.startsWith('@') ? trimmed : `@${trimmed}`;
  return clean.toLowerCase();
}

/**
 * Validate allowed characters and length for username (3-25 chars without @)
 */
function isValidUsername(username) {
  if (!username) return false;
  const handle = username.startsWith('@') ? username.substring(1) : username;
  if (handle.length < 3 || handle.length > 25) return false;
  return /^[a-zA-Z0-9_]+$/.test(handle);
}

/**
 * Sanitize User object before sending across the wire (PRD Section 8 - Privacy)
 * Never exposes full phone number to other users.
 * Never exposes backend tokens or secrets.
 */
function sanitizeUser(user, isOwner = false) {
  if (!user) return null;
  const copy = { ...user };
  if (!isOwner) {
    // Hide phone number completely from public responses
    delete copy.phoneNumber;
  }
  return copy;
}

/**
 * Express Authentication Middleware (PRD Section 15)
 * Enforces token verification; User A cannot edit User B.
 */
function authenticateToken(req, res, next) {
  const authHeader = req.headers['authorization'];
  const token = (authHeader && authHeader.startsWith('Bearer '))
    ? authHeader.substring(7)
    : (req.body?.sessionToken || req.query?.sessionToken);

  if (!token || !activeSessions.has(token)) {
    return res.status(401).json({
      success: false,
      error: 'Unauthorized. Authentication token is missing or expired.',
    });
  }

  const session = activeSessions.get(token);
  if (Date.now() > session.expiresAt) {
    activeSessions.delete(token);
    return res.status(401).json({
      success: false,
      error: 'Session expired. Please verify your phone again.',
    });
  }

  req.session = session;
  req.sessionToken = token;
  req.userId = session.userId;
  req.phoneNumber = session.phoneNumber;
  next();
}

/**
 * Validate E.164 phone format
 * Format: + followed by 1 to 15 digits (e.g. +923001234567, +14155552671)
 */
function isValidE164(phone) {
  if (!phone || typeof phone !== 'string') return false;
  const trimmed = phone.trim();
  return /^\+[1-9]\d{7,14}$/.test(trimmed);
}

/**
 * Check rate limits for sending OTP
 */
function checkSendRateLimits(phoneNumber) {
  const now = Date.now();

  // 1. Resend cooldown: 60 seconds
  const lastSend = resendTimestamps.get(phoneNumber);
  if (lastSend && now - lastSend < 60 * 1000) {
    const remainingSec = Math.ceil((60 * 1000 - (now - lastSend)) / 1000);
    return {
      allowed: false,
      status: 429,
      error: 'Please wait before requesting another code.',
      cooldownRemaining: remainingSec,
    };
  }

  // 2. Window limit: max 5 requests per 10 minutes
  const timestamps = (requestCounts.get(phoneNumber) || []).filter(
    (ts) => now - ts < 10 * 60 * 1000
  );
  if (timestamps.length >= 5) {
    return {
      allowed: false,
      status: 429,
      error: 'Too many attempts. Please try again later.',
    };
  }

  return { allowed: true };
}

/**
 * Helper: Check if external SMS provider (Twilio Verify) credentials are configured
 */
function getSmsProviderConfig() {
  const accountSid = (process.env.TWILIO_ACCOUNT_SID || '').trim();
  const authToken = (process.env.TWILIO_AUTH_TOKEN || '').trim();
  const verifyServiceSid = (process.env.TWILIO_VERIFY_SERVICE_SID || '').trim();

  const isConfigured = Boolean(
    accountSid &&
    authToken &&
    verifyServiceSid &&
    !accountSid.includes('XXXX') &&
    !accountSid.includes('your_twilio_') &&
    !authToken.includes('XXXX') &&
    !authToken.includes('your_twilio_') &&
    !verifyServiceSid.includes('XXXX') &&
    !verifyServiceSid.includes('your_twilio_')
  );

  return {
    accountSid,
    authToken,
    verifyServiceSid,
    isConfigured,
  };
}

// --- API Endpoints ---

/**
 * Health & Configuration Check (Requirement 7)
 * GET /api/health and GET /health
 * Expected response:
 * {
 *   "success": true,
 *   "service": "OLIVE SMS Authentication",
 *   "status": "running"
 * }
 */
app.get(['/api/health', '/health'], (req, res) => {
  const config = getSmsProviderConfig();
  res.json({
    success: true,
    service: 'OLIVE SMS Authentication',
    status: 'running',
    smsProvider: 'Twilio Verify',
    providerConfigured: config.isConfigured,
    timestamp: new Date().toISOString(),
  });
});

/**
 * POST /api/auth/send-otp (and alias /api/auth/otp/send)
 * Initiates real SMS OTP dispatch through external SMS provider (Twilio Verify).
 */
app.post(['/api/auth/send-otp', '/api/auth/otp/send'], async (req, res) => {
  try {
    const rawPhone = req.body?.phoneNumber || req.body?.phone;

    if (!rawPhone) {
      return res.status(400).json({
        success: false,
        error: 'Phone number is required.',
      });
    }

    const trimmedPhone = rawPhone.toString().trim();

    // 1. Phone number validation
    if (!isValidE164(trimmedPhone)) {
      return res.status(400).json({
        success: false,
        error: 'Invalid phone number format. Please provide a valid E.164 number (e.g., +923001234567).',
      });
    }

    // 2. Rate limit check
    const rateLimit = checkSendRateLimits(trimmedPhone);
    if (!rateLimit.allowed) {
      return res.status(rateLimit.status).json({
        success: false,
        error: rateLimit.error,
        cooldownRemaining: rateLimit.cooldownRemaining,
      });
    }

    // 3. Provider Configuration check
    const config = getSmsProviderConfig();
    if (!config.isConfigured) {
      console.warn(`[SMS Backend] OTP send attempted for ${trimmedPhone} but SMS provider is not configured.`);
      return res.status(503).json({
        success: false,
        code: 'PROVIDER_NOT_CONFIGURED',
        error: 'SMS provider is not configured on the backend.',
      });
    }

    // 4. Call Twilio Verify API
    const twilioUrl = `https://verify.twilio.com/v2/Services/${config.verifyServiceSid}/Verifications`;
    const basicAuth = Buffer.from(`${config.accountSid}:${config.authToken}`).toString('base64');

    const params = new URLSearchParams();
    params.append('To', trimmedPhone);
    params.append('Channel', 'sms');

    console.log(`[SMS Backend] Dispatching SMS OTP to ${trimmedPhone} via Twilio Verify...`);

    const twilioResponse = await fetch(twilioUrl, {
      method: 'POST',
      headers: {
        'Authorization': `Basic ${basicAuth}`,
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      body: params.toString(),
    });

    const twilioData = await twilioResponse.json();

    if (!twilioResponse.ok) {
      console.error('[SMS Backend] Twilio Verify error response:', twilioData);
      let errorMsg = 'Unable to send verification SMS.';
      if (twilioData.code === 21211) {
        errorMsg = 'Invalid phone number.';
      } else if (twilioData.code === 60203) {
        errorMsg = 'Verification code expired. Please try again.';
      } else if (twilioData.code === 21608) {
        errorMsg = 'This phone number is unverified in your Twilio Trial account. Please verify it in the Twilio Console.';
      } else if (twilioData.message) {
        errorMsg = twilioData.message;
      }
      return res.status(twilioResponse.status >= 500 ? 502 : 400).json({
        success: false,
        error: errorMsg,
        providerCode: twilioData.code,
      });
    }

    // Record successful dispatch for rate-limiting
    const now = Date.now();
    resendTimestamps.set(trimmedPhone, now);
    const existingCounts = requestCounts.get(trimmedPhone) || [];
    existingCounts.push(now);
    requestCounts.set(trimmedPhone, existingCounts);
    attemptCounts.set(trimmedPhone, 0); // Reset failed attempts counter

    console.log(`[SMS Backend] Verification SMS dispatched successfully to ${trimmedPhone}. Twilio SID: ${twilioData.sid}`);

    return res.json({
      success: true,
      status: twilioData.status || 'pending',
      cooldownSeconds: 60,
      message: 'Verification code sent to your phone.',
    });
  } catch (err) {
    console.error('[SMS Backend] Unexpected error in /api/auth/otp/send:', err);
    return res.status(500).json({
      success: false,
      error: 'Server error while sending verification SMS. Please try again later.',
    });
  }
});

/**
 * POST /api/auth/verify-otp (and alias /api/auth/otp/verify)
 * Verifies 6-digit OTP code against external SMS provider (Twilio Verify).
 * Never verifies client-side; authoritative check is conducted via Twilio.
 */
app.post(['/api/auth/verify-otp', '/api/auth/otp/verify'], async (req, res) => {
  try {
    const rawPhone = req.body?.phoneNumber || req.body?.phone;
    const code = req.body?.code || req.body?.otp;

    if (!rawPhone || !code) {
      return res.status(400).json({
        success: false,
        error: 'Phone number and verification code are required.',
      });
    }

    const trimmedPhone = rawPhone.toString().trim();
    const trimmedCode = code.toString().trim();

    if (!isValidE164(trimmedPhone)) {
      return res.status(400).json({
        success: false,
        error: 'Invalid phone number format.',
      });
    }

    // 1. Validate 6-digit numerical format
    if (!/^\d{6}$/.test(trimmedCode)) {
      return res.status(400).json({
        success: false,
        error: 'Invalid verification code. Please try again.',
      });
    }

    // 2. Maximum verification attempts check
    const currentAttempts = (attemptCounts.get(trimmedPhone) || 0) + 1;
    attemptCounts.set(trimmedPhone, currentAttempts);

    if (currentAttempts > 5) {
      return res.status(429).json({
        success: false,
        error: 'Too many attempts. Please try again later.',
      });
    }

    // 3. Provider Configuration check
    const config = getSmsProviderConfig();
    if (!config.isConfigured) {
      console.warn(`[SMS Backend] OTP verify attempted for ${trimmedPhone} but SMS provider is not configured.`);
      return res.status(503).json({
        success: false,
        code: 'PROVIDER_NOT_CONFIGURED',
        error: 'SMS provider is not configured on the backend.',
      });
    }

    // 4. Call Twilio VerificationCheck API
    const twilioCheckUrl = `https://verify.twilio.com/v2/Services/${config.verifyServiceSid}/VerificationCheck`;
    const basicAuth = Buffer.from(`${config.accountSid}:${config.authToken}`).toString('base64');

    const params = new URLSearchParams();
    params.append('To', trimmedPhone);
    params.append('Code', trimmedCode);

    console.log(`[SMS Backend] Verifying code for ${trimmedPhone} with Twilio Verify...`);

    const twilioResponse = await fetch(twilioCheckUrl, {
      method: 'POST',
      headers: {
        'Authorization': `Basic ${basicAuth}`,
        'Content-Type': 'application/x-www-form-urlencoded',
      },
      body: params.toString(),
    });

    const twilioData = await twilioResponse.json();

    if (!twilioResponse.ok) {
      console.error('[SMS Backend] Twilio VerificationCheck error:', twilioData);
      let errorMsg = 'Invalid verification code. Please try again.';
      if (twilioData.code === 60200) {
        errorMsg = 'Invalid verification code. Please try again.';
      } else if (twilioData.code === 60202) {
        errorMsg = 'Too many attempts. Please try again later.';
      } else if (twilioData.code === 60203) {
        errorMsg = 'Verification code expired. Please try again.';
      } else if (twilioData.message) {
        errorMsg = twilioData.message;
      }
      return res.status(twilioResponse.status >= 500 ? 502 : 400).json({
        success: false,
        verified: false,
        error: errorMsg,
        providerCode: twilioData.code,
      });
    }

    // 5. Authoritative check: status must be approved and valid === true
    if (twilioData.status !== 'approved' || twilioData.valid !== true) {
      console.log(`[SMS Backend] Verification rejected for ${trimmedPhone}. Twilio status: ${twilioData.status}`);
      return res.status(400).json({
        success: false,
        verified: false,
        error: 'Invalid verification code. Please try again.',
      });
    }

    // 6. Success! Reset attempt counters and issue an authoritative session token
    attemptCounts.delete(trimmedPhone);

    const sessionToken = `olive_session_${crypto.randomBytes(32).toString('hex')}`;
    const expiresAt = Date.now() + 30 * 24 * 60 * 60 * 1000; // 30-day session

    // Deterministic unique user ID derived from phone number
    const uidHash = crypto.createHash('sha256').update(`olive_${trimmedPhone}`).digest('hex').substring(0, 20);
    const userId = `u_${uidHash}`;

    activeSessions.set(sessionToken, {
      phoneNumber: trimmedPhone,
      userId: userId,
      createdAt: Date.now(),
      expiresAt: expiresAt,
    });

    console.log(`[SMS Backend] OTP verified successfully for ${trimmedPhone}. Generated session: ${sessionToken.substring(0, 15)}...`);

    // Check if user already has a completed profile in the database
    const existingUser = usersMap.get(userId) || (phoneIndex.has(trimmedPhone) ? usersMap.get(phoneIndex.get(trimmedPhone)) : null);

    return res.json({
      success: true,
      verified: true,
      status: 'approved',
      sessionToken: sessionToken,
      userId: userId,
      phoneNumber: trimmedPhone,
      expiresAt: expiresAt,
      hasProfile: Boolean(existingUser),
      user: existingUser ? sanitizeUser(existingUser, true) : null,
      message: 'Phone number verified successfully.',
    });
  } catch (err) {
    console.error('[SMS Backend] Unexpected error in /api/auth/otp/verify:', err);
    return res.status(500).json({
      success: false,
      error: 'Server error while verifying code. Please try again later.',
    });
  }
});

/**
 * POST /api/auth/session/validate
 * Validates active session token for automatic login on app restart.
 */
app.post('/api/auth/session/validate', (req, res) => {
  const { sessionToken } = req.body || {};
  if (!sessionToken || !activeSessions.has(sessionToken)) {
    return res.json({ valid: false });
  }

  const session = activeSessions.get(sessionToken);
  if (Date.now() > session.expiresAt) {
    activeSessions.delete(sessionToken);
    return res.json({ valid: false, error: 'Session expired' });
  }

  const user = usersMap.get(session.userId);

  return res.json({
    valid: true,
    phoneNumber: session.phoneNumber,
    userId: session.userId,
    expiresAt: session.expiresAt,
    hasProfile: Boolean(user),
    user: user ? sanitizeUser(user, true) : null,
  });
});

/**
 * POST /api/auth/logout
 * Securely destroys session token on logout and sets user offline.
 */
app.post('/api/auth/logout', (req, res) => {
  const { sessionToken } = req.body || {};
  if (sessionToken && activeSessions.has(sessionToken)) {
    const session = activeSessions.get(sessionToken);
    if (session && usersMap.has(session.userId)) {
      const user = usersMap.get(session.userId);
      user.onlineStatus = 'OFFLINE';
      user.lastSeen = Date.now();
      saveUsersToDisk();
    }
    activeSessions.delete(sessionToken);
  }
  return res.json({ success: true, message: 'Logged out successfully.' });
});

// ============================================================================
// --- PART 2: USER PROFILE & USER DATABASE ENDPOINTS ---
// ============================================================================

/**
 * GET /api/users/check-username
 * Real server-side uniqueness and validation check for usernames (PRD Section 6)
 * Query: ?username=@...&userId=...
 */
app.get('/api/users/check-username', (req, res) => {
  const rawUsername = req.query.username || '';
  const currentUserId = req.query.userId || '';

  const clean = formatUsername(rawUsername);
  if (!isValidUsername(clean)) {
    return res.json({
      success: false,
      available: false,
      message: 'Username must be 3-25 characters and contain only letters, numbers, and underscores.',
    });
  }

  const existingOwnerId = usernameIndex.get(clean);
  if (existingOwnerId && existingOwnerId !== currentUserId) {
    return res.json({
      success: true,
      available: false,
      message: 'Username already taken',
    });
  }

  return res.json({
    success: true,
    available: true,
    message: 'Username available ✓',
  });
});

/**
 * GET /api/users/me
 * Retrieves authenticated user's profile (PRD Section 16)
 */
app.get('/api/users/me', authenticateToken, (req, res) => {
  const user = usersMap.get(req.userId);
  if (!user) {
    return res.json({
      success: true,
      hasProfile: false,
      user: null,
      message: 'User profile not yet completed.',
    });
  }

  return res.json({
    success: true,
    hasProfile: true,
    user: sanitizeUser(user, true),
  });
});

/**
 * GET /api/users/profile/:userId
 * Retrieves another user's public profile (PRD Section 4 & 8)
 * Never exposes phone numbers or sensitive credentials to other users.
 */
app.get('/api/users/profile/:userId', (req, res) => {
  const { userId } = req.params;
  const user = usersMap.get(userId);
  if (!user) {
    return res.status(404).json({
      success: false,
      error: 'Profile not found.',
    });
  }

  const authHeader = req.headers['authorization'];
  const token = authHeader && authHeader.startsWith('Bearer ') ? authHeader.substring(7) : null;
  const isOwner = token && activeSessions.get(token)?.userId === userId;

  return res.json({
    success: true,
    user: sanitizeUser(user, isOwner),
  });
});

/**
 * POST /api/users/profile
 * First-Time Profile Creation after OTP verification (PRD Section 2 & 3)
 */
app.post('/api/users/profile', authenticateToken, (req, res) => {
  try {
    const { username, displayName, bio, country, profileImage } = req.body || {};

    // 1. Validate display name
    const trimmedDisplayName = (displayName || '').trim();
    if (trimmedDisplayName.length < 2 || trimmedDisplayName.length > 50) {
      return res.status(400).json({
        success: false,
        error: 'Display name must be between 2 and 50 characters.',
      });
    }

    // 2. Validate username
    const formattedHandle = formatUsername(username);
    if (!isValidUsername(formattedHandle)) {
      return res.status(400).json({
        success: false,
        error: 'Username must be 3-25 characters and contain only letters, numbers, and underscores.',
      });
    }

    // 3. Uniqueness check
    const existingOwner = usernameIndex.get(formattedHandle);
    if (existingOwner && existingOwner !== req.userId) {
      return res.status(409).json({
        success: false,
        error: `Username ${formattedHandle} is already taken. Please choose another.`,
      });
    }

    // 4. Default membership is strictly BASIC (PRD Section 13)
    const now = Date.now();
    const existing = usersMap.get(req.userId);

    const userRecord = {
      userId: req.userId,
      phoneNumber: req.phoneNumber, // Associated with verified account (protected)
      username: formattedHandle,
      displayName: trimmedDisplayName,
      profileImage: profileImage || existing?.profileImage || '',
      bio: (bio || '').trim(),
      country: (country || 'United States').trim(),
      membership: existing?.membership || 'BASIC', // Android client cannot self-promote (PRD Section 13)
      onlineStatus: 'ONLINE',
      lastSeen: now,
      createdAt: existing?.createdAt || now,
      updatedAt: now,
      relationshipStatus: 'Add Friend',
    };

    // Update indexes atomically
    if (existing && existing.username) {
      usernameIndex.delete(existing.username.toLowerCase());
    }
    usersMap.set(req.userId, userRecord);
    usernameIndex.set(formattedHandle, req.userId);
    phoneIndex.set(req.phoneNumber, req.userId);

    saveUsersToDisk();

    console.log(`[User DB] Profile created/saved for user ${req.userId} (${formattedHandle})`);

    return res.json({
      success: true,
      message: 'Profile saved successfully.',
      user: sanitizeUser(userRecord, true),
    });
  } catch (err) {
    console.error('[User DB] Error saving profile:', err);
    return res.status(500).json({
      success: false,
      error: 'Server error while saving profile. Please try again.',
    });
  }
});

/**
 * PUT /api/users/profile
 * Edit Profile for Authenticated User (PRD Section 5, 13, 15)
 * Enforces: User A cannot edit User B's profile.
 * Phone number cannot be edited from regular edit profile screen.
 * Client cannot self-promote membership.
 */
app.put('/api/users/profile', authenticateToken, (req, res) => {
  try {
    const user = usersMap.get(req.userId);
    if (!user) {
      return res.status(404).json({
        success: false,
        error: 'Profile not found. Please complete initial setup first.',
      });
    }

    const { username, displayName, bio, country, profileImage } = req.body || {};

    // Validate Display Name if provided
    if (displayName !== undefined) {
      const trimmedName = displayName.trim();
      if (trimmedName.length < 2 || trimmedName.length > 50) {
        return res.status(400).json({
          success: false,
          error: 'Display name must be between 2 and 50 characters.',
        });
      }
      user.displayName = trimmedName;
    }

    // Validate and atomically update username if changed
    if (username !== undefined) {
      const formattedHandle = formatUsername(username);
      if (!isValidUsername(formattedHandle)) {
        return res.status(400).json({
          success: false,
          error: 'Username must be 3-25 characters and contain only letters, numbers, and underscores.',
        });
      }
      const existingOwner = usernameIndex.get(formattedHandle);
      if (existingOwner && existingOwner !== req.userId) {
        return res.status(409).json({
          success: false,
          error: 'Username already taken',
        });
      }
      // Re-index
      usernameIndex.delete(user.username.toLowerCase());
      user.username = formattedHandle;
      usernameIndex.set(formattedHandle, req.userId);
    }

    if (bio !== undefined) {
      user.bio = bio.trim();
    }

    if (country !== undefined) {
      user.country = country.trim();
    }

    if (profileImage !== undefined) {
      user.profileImage = profileImage;
    }

    // Explicitly prohibit phone number edits through standard profile endpoint (PRD Section 5)
    // Explicitly prohibit client membership manipulation (PRD Section 13)

    user.updatedAt = Date.now();
    saveUsersToDisk();

    console.log(`[User DB] Profile updated for user ${req.userId} (${user.username})`);

    return res.json({
      success: true,
      message: 'Profile updated successfully.',
      user: sanitizeUser(user, true),
    });
  } catch (err) {
    console.error('[User DB] Error updating profile:', err);
    return res.status(500).json({
      success: false,
      error: 'Server error while updating profile.',
    });
  }
});

/**
 * POST /api/users/avatar
 * Uploads profile avatar image file to backend storage (PRD Section 7)
 * Stores file on disk and saves URL reference in database.
 */
app.post('/api/users/avatar', authenticateToken, (req, res) => {
  try {
    const { imageBase64, contentType } = req.body || {};
    if (!imageBase64) {
      return res.status(400).json({
        success: false,
        error: 'No image data provided.',
      });
    }

    // Strip optional data URI prefix e.g. "data:image/jpeg;base64,"
    const base64Clean = imageBase64.replace(/^data:image\/\w+;base64,/, '');
    const buffer = Buffer.from(base64Clean, 'base64');

    // Limit avatar size to 5MB
    if (buffer.length > 5 * 1024 * 1024) {
      return res.status(400).json({
        success: false,
        error: 'Image is too large. Maximum allowed size is 5MB.',
      });
    }

    const ext = contentType?.includes('png') ? 'png' : 'jpg';
    const filename = `avatar_${req.userId}_${Date.now()}.${ext}`;
    const filePath = path.join(AVATARS_DIR, filename);

    fs.writeFileSync(filePath, buffer);

    // Build URL accessible from client
    const host = req.get('host') || `10.0.2.2:${PORT}`;
    const protocol = req.protocol || 'http';
    const imageUrl = `${protocol}://${host}/uploads/avatars/${filename}`;

    // Update user record if exists
    const user = usersMap.get(req.userId);
    if (user) {
      user.profileImage = imageUrl;
      user.updatedAt = Date.now();
      saveUsersToDisk();
    }

    console.log(`[Storage] Avatar uploaded for user ${req.userId}: ${imageUrl}`);

    return res.json({
      success: true,
      imageUrl: imageUrl,
      relativePath: `/uploads/avatars/${filename}`,
      message: 'Profile image uploaded successfully.',
    });
  } catch (err) {
    console.error('[Storage] Error uploading avatar:', err);
    return res.status(500).json({
      success: false,
      error: 'Failed to upload profile image.',
    });
  }
});

/**
 * DELETE /api/users/avatar
 * Removes profile avatar picture (PRD Section 7)
 */
app.delete('/api/users/avatar', authenticateToken, (req, res) => {
  try {
    const user = usersMap.get(req.userId);
    if (user) {
      user.profileImage = '';
      user.updatedAt = Date.now();
      saveUsersToDisk();
    }
    return res.json({
      success: true,
      message: 'Profile image removed.',
    });
  } catch (err) {
    return res.status(500).json({
      success: false,
      error: 'Failed to delete avatar.',
    });
  }
});

/**
 * GET /api/users/search
 * User Search by username or display name with server-side filtering (PRD Section 9 & 10)
 * Query: ?q=query
 */
app.get('/api/users/search', authenticateToken, (req, res) => {
  try {
    const query = (req.query.q || '').toString().trim().toLowerCase();
    if (!query || query.length < 1) {
      return res.json({ success: true, results: [] });
    }

    const cleanQuery = query.startsWith('@') ? query.substring(1) : query;

    const results = [];
    for (const user of usersMap.values()) {
      // Exclude self from search results
      if (user.userId === req.userId) continue;

      const userHandle = (user.username || '').toLowerCase().replace('@', '');
      const userDisplay = (user.displayName || '').toLowerCase();

      if (userHandle.includes(cleanQuery) || userDisplay.includes(cleanQuery)) {
        // Sanitize: never expose phone number or auth credentials! (PRD Section 8 & 9)
        results.push({
          ...sanitizeUser(user, false),
          relationshipStatus: 'Add Friend', // Structure ready for Part 4
        });
      }

      if (results.length >= 25) break; // Reasonable limit
    }

    return res.json({
      success: true,
      results: results,
    });
  } catch (err) {
    console.error('[User Search] Error searching users:', err);
    return res.status(500).json({
      success: false,
      error: 'Server error during user search.',
    });
  }
});

/**
 * POST /api/users/presence/heartbeat
 * Updates authenticated user's online status and last seen timestamp (PRD Section 11 & 12)
 */
app.post('/api/users/presence/heartbeat', authenticateToken, (req, res) => {
  const user = usersMap.get(req.userId);
  if (user) {
    user.onlineStatus = 'ONLINE';
    user.lastSeen = Date.now();
  }
  return res.json({ success: true, status: 'ONLINE', timestamp: Date.now() });
});

/**
 * POST /api/users/presence/offline
 * Sets authenticated user's status to OFFLINE (PRD Section 11 & 12)
 */
app.post('/api/users/presence/offline', authenticateToken, (req, res) => {
  const user = usersMap.get(req.userId);
  if (user) {
    user.onlineStatus = 'OFFLINE';
    user.lastSeen = Date.now();
    saveUsersToDisk();
  }
  return res.json({ success: true, status: 'OFFLINE', timestamp: Date.now() });
});

/**
 * DELETE /api/users/account
 * Account Deletion Preparation (PRD Section 17)
 */
app.delete('/api/users/account', authenticateToken, (req, res) => {
  try {
    const user = usersMap.get(req.userId);
    if (user) {
      if (user.username) usernameIndex.delete(user.username.toLowerCase());
      if (user.phoneNumber) phoneIndex.delete(user.phoneNumber);
      usersMap.delete(req.userId);
      saveUsersToDisk();
    }
    // Invalidate active session
    activeSessions.delete(req.sessionToken);

    console.log(`[Account] User account deleted: ${req.userId}`);
    return res.json({
      success: true,
      message: 'Account successfully removed.',
    });
  } catch (err) {
    console.error('[Account] Error deleting account:', err);
    return res.status(500).json({
      success: false,
      error: 'Failed to delete account.',
    });
  }
});

app.listen(PORT, '0.0.0.0', () => {
  const config = getSmsProviderConfig();
  console.log(`====================================================`);
  console.log(`Olive Secure SMS OTP Backend running on port ${PORT}`);
  console.log(`Provider configured: ${config.isConfigured ? 'YES' : 'NO'}`);
  if (!config.isConfigured) {
    console.log(`Note: Required environment variables in backend/.env:`);
    console.log(`  - TWILIO_ACCOUNT_SID`);
    console.log(`  - TWILIO_AUTH_TOKEN`);
    console.log(`  - TWILIO_VERIFY_SERVICE_SID`);
  }
  console.log(`====================================================`);
});
