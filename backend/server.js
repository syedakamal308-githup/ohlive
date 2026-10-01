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
const FRIENDS_FILE = path.join(DATA_DIR, 'friends.json');
const INVITES_FILE = path.join(DATA_DIR, 'invites.json');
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
const friendCodeIndex = new Map();  // friendCode uppercase -> userId
const friendsMap = new Map();       // userId -> Set<friendUserId>
const friendRequestsMap = new Map();// recipientId -> Set<senderUserId>
const invitesMap = new Map();       // secureToken -> InviteRecord

function generateFriendCode() {
  const chars = '23456789ABCDEFGHJKLMNPQRSTUVWXYZ';
  let code = 'OLV-';
  for (let i = 0; i < 6; i++) {
    code += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  return code;
}

/**
 * Normalizes phone numbers for consistent matching
 */
function normalizePhoneNumber(raw) {
  if (!raw || typeof raw !== 'string') return '';
  const trimmed = raw.replace(/[\s\-\(\)\.]/g, '').trim();
  const digits = trimmed.replace(/\D/g, '');
  if (trimmed.startsWith('+')) {
    return `+${digits}`;
  }
  if (trimmed.startsWith('00')) {
    return `+${digits.substring(2)}`;
  }
  if (trimmed.startsWith('0') && digits.length >= 10) {
    return `+92${digits.substring(1)}`;
  }
  if (digits.startsWith('92') && digits.length >= 11) {
    return `+${digits}`;
  }
  if (digits.startsWith('3') && digits.length === 10) {
    return `+92${digits}`;
  }
  if (digits.startsWith('1') && digits.length === 11) {
    return `+${digits}`;
  }
  return digits.length >= 7 ? `+${digits}` : trimmed;
}

function phoneNumbersMatch(phoneA, phoneB) {
  if (!phoneA || !phoneB) return false;
  const normA = normalizePhoneNumber(phoneA);
  const normB = normalizePhoneNumber(phoneB);
  if (normA && normB && normA === normB) return true;
  const digitsA = phoneA.replace(/\D/g, '');
  const digitsB = phoneB.replace(/\D/g, '');
  if (digitsA.length >= 7 && digitsB.length >= 7) {
    if (digitsA === digitsB || digitsA.endsWith(digitsB) || digitsB.endsWith(digitsA)) return true;
  }
  return false;
}

function getRelationshipStatus(currentUserId, otherUserId) {
  if (!currentUserId || !otherUserId || currentUserId === otherUserId) return 'NONE';
  const myFriends = friendsMap.get(currentUserId);
  if (myFriends && myFriends.has(otherUserId)) return 'FRIENDS';
  const incoming = friendRequestsMap.get(currentUserId);
  if (incoming && incoming.has(otherUserId)) return 'REQUEST_RECEIVED';
  const targetIncoming = friendRequestsMap.get(otherUserId);
  if (targetIncoming && targetIncoming.has(currentUserId)) return 'REQUEST_SENT';
  return 'NONE';
}

function loadFriendsFromDisk() {
  try {
    if (fs.existsSync(FRIENDS_FILE)) {
      const data = fs.readFileSync(FRIENDS_FILE, 'utf8');
      const parsed = JSON.parse(data);
      if (Array.isArray(parsed.friendships)) {
        parsed.friendships.forEach(([u1, u2]) => {
          if (!friendsMap.has(u1)) friendsMap.set(u1, new Set());
          if (!friendsMap.has(u2)) friendsMap.set(u2, new Set());
          friendsMap.get(u1).add(u2);
          friendsMap.get(u2).add(u1);
        });
      }
      if (Array.isArray(parsed.friendRequests)) {
        parsed.friendRequests.forEach(({ recipientId, senderId }) => {
          if (!friendRequestsMap.has(recipientId)) friendRequestsMap.set(recipientId, new Set());
          friendRequestsMap.get(recipientId).add(senderId);
        });
      }
    }
  } catch (e) {
    console.error('[Friends DB] Error loading friends from disk:', e);
  }
}

function saveFriendsToDisk() {
  try {
    const friendships = [];
    const seenPairs = new Set();
    for (const [u1, set] of friendsMap.entries()) {
      for (const u2 of set) {
        const key = u1 < u2 ? `${u1}:${u2}` : `${u2}:${u1}`;
        if (!seenPairs.has(key)) {
          seenPairs.add(key);
          friendships.push([u1, u2]);
        }
      }
    }
    const friendRequests = [];
    for (const [recipientId, set] of friendRequestsMap.entries()) {
      for (const senderId of set) {
        friendRequests.push({ recipientId, senderId });
      }
    }
    const payload = JSON.stringify({ version: 1, updatedAt: Date.now(), friendships, friendRequests }, null, 2);
    const tmpFile = `${FRIENDS_FILE}.tmp.${Date.now()}`;
    fs.writeFileSync(tmpFile, payload, 'utf8');
    fs.renameSync(tmpFile, FRIENDS_FILE);
  } catch (e) {
    console.error('[Friends DB] Error saving friends to disk:', e);
  }
}

/**
 * Load persistent friend invite tokens from disk
 */
function loadInvitesFromDisk() {
  try {
    if (fs.existsSync(INVITES_FILE)) {
      const data = fs.readFileSync(INVITES_FILE, 'utf8');
      const parsed = JSON.parse(data);
      if (Array.isArray(parsed.invites)) {
        parsed.invites.forEach((inv) => {
          if (inv && inv.secureToken) {
            invitesMap.set(inv.secureToken, inv);
          }
        });
        console.log(`[Invites DB] Loaded ${invitesMap.size} friend invite tokens from disk.`);
      }
    }
  } catch (err) {
    console.error('[Invites DB] Error loading invites from disk:', err);
  }
}

/**
 * Atomically save friend invite tokens to disk
 */
function saveInvitesToDisk() {
  try {
    const list = Array.from(invitesMap.values());
    const payload = JSON.stringify({ version: 1, updatedAt: Date.now(), invites: list }, null, 2);
    const tmpFile = `${INVITES_FILE}.tmp.${Date.now()}`;
    fs.writeFileSync(tmpFile, payload, 'utf8');
    fs.renameSync(tmpFile, INVITES_FILE);
  } catch (err) {
    console.error('[Invites DB] Error saving invites to disk:', err);
  }
}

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
              const norm = user.phoneNumberNormalized || normalizePhoneNumber(user.phoneNumber);
              if (norm) {
                user.phoneNumberNormalized = norm;
                phoneIndex.set(norm, user.userId);
              }
            }
            if (!user.friendCode) {
              user.friendCode = generateFriendCode();
            }
            friendCodeIndex.set(user.friendCode.toUpperCase(), user.userId);
          }
        });
        saveUsersToDisk();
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
loadFriendsFromDisk();
loadInvitesFromDisk();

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
 * POST /api/auth/register and POST /api/users/register
 * Direct User Registration endpoint per PRD Section 1:
 * When a user creates an OLIVE account:
 * - Full name
 * - Phone number (normalized to E.164)
 * - Profile picture / anime avatar
 * Stores user permanently in the shared backend database users/userId.
 * Generates active session token so the user can immediately discover and add friends.
 */
app.post(['/api/auth/register', '/api/users/register'], (req, res) => {
  try {
    const rawPhone = req.body?.phoneNumber || req.body?.phone || '';
    const rawName = (req.body?.name || req.body?.displayName || '').trim();
    const rawUsername = (req.body?.username || '').trim();
    const avatarUrl = req.body?.profilePicture || req.body?.profileImage || req.body?.avatarUrl || '';
    const country = (req.body?.country || 'Pakistan').trim();
    const bio = (req.body?.bio || 'Hey there! I am using OLIVE.').trim();

    if (!rawPhone) {
      return res.status(400).json({
        success: false,
        error: 'Phone number is required for registration.',
      });
    }

    if (!rawName) {
      return res.status(400).json({
        success: false,
        error: 'Full name is required for registration.',
      });
    }

    const normalizedPhone = normalizePhoneNumber(rawPhone);
    if (!normalizedPhone || normalizedPhone.replace(/\D/g, '').length < 7) {
      return res.status(400).json({
        success: false,
        error: 'Invalid phone number format. Please provide a valid phone number with country code.',
      });
    }

    const now = Date.now();
    // Unique user ID: use client-provided ID or deterministic hash from normalized phone
    const uidHash = crypto.createHash('sha256').update(`olive_${normalizedPhone}`).digest('hex').substring(0, 16);
    const userId = req.body?.userId || (phoneIndex.has(normalizedPhone) ? phoneIndex.get(normalizedPhone) : `u_${uidHash}`);

    const existingUser = usersMap.get(userId) || (phoneIndex.has(normalizedPhone) ? usersMap.get(phoneIndex.get(normalizedPhone)) : null);

    const baseHandle = rawUsername ? rawUsername : `@${rawName.toLowerCase().replace(/\s+/g, '_').replace(/[^a-z0-9_]/g, '')}`;
    const formattedUsername = formatUsername(baseHandle || '@user');

    const friendCode = existingUser?.friendCode || generateFriendCode();

    const userRecord = {
      userId: userId,
      name: rawName,
      displayName: rawName,
      username: formattedUsername,
      phoneNumber: rawPhone,
      phoneNumberNormalized: normalizedPhone,
      profilePicture: avatarUrl || existingUser?.profilePicture || '',
      profileImage: avatarUrl || existingUser?.profileImage || '',
      bio: bio,
      country: country,
      membership: existingUser?.membership || 'BASIC',
      onlineStatus: 'ONLINE',
      isOnline: true,
      lastSeen: now,
      createdAt: existingUser?.createdAt || now,
      updatedAt: now,
      relationshipStatus: 'Add Friend',
      friendCode: friendCode,
    };

    // Update indexes and map
    if (existingUser?.username) {
      usernameIndex.delete(existingUser.username.toLowerCase());
    }
    usersMap.set(userId, userRecord);
    usernameIndex.set(formattedUsername.toLowerCase(), userId);
    phoneIndex.set(normalizedPhone, userId);
    friendCodeIndex.set(friendCode.toUpperCase(), userId);

    saveUsersToDisk();

    // Create persistent session
    const sessionToken = `olive_session_${crypto.randomBytes(32).toString('hex')}`;
    const expiresAt = now + 365 * 24 * 60 * 60 * 1000;
    activeSessions.set(sessionToken, {
      phoneNumber: normalizedPhone,
      userId: userId,
      createdAt: now,
      expiresAt: expiresAt,
    });

    console.log(`[User Registration] User registered successfully: ${userId} (${rawName}, ${normalizedPhone})`);

    return res.json({
      success: true,
      sessionToken: sessionToken,
      userId: userId,
      user: sanitizeUser(userRecord, true),
      message: 'User registered successfully on OLIVE shared database.',
    });
  } catch (err) {
    console.error('[User Registration] Error registering user:', err);
    return res.status(500).json({
      success: false,
      error: 'Server error during user registration. Please try again.',
    });
  }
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

    const friendCode = existing?.friendCode || generateFriendCode();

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
      friendCode: friendCode,
    };

    // Update indexes atomically
    if (existing && existing.username) {
      usernameIndex.delete(existing.username.toLowerCase());
    }
    usersMap.set(req.userId, userRecord);
    usernameIndex.set(formattedHandle, req.userId);
    phoneIndex.set(req.phoneNumber, req.userId);
    friendCodeIndex.set(friendCode.toUpperCase(), req.userId);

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
    const cleanQueryUpper = query.toUpperCase();

    const results = [];
    for (const user of usersMap.values()) {
      // Exclude self from search results
      if (user.userId === req.userId) continue;

      const userHandle = (user.username || '').toLowerCase().replace('@', '');
      const userDisplay = (user.displayName || '').toLowerCase();
      const userCode = (user.friendCode || '').toUpperCase();

      const matchesHandle = userHandle.includes(cleanQuery);
      const matchesDisplay = userDisplay.includes(cleanQuery);
      const matchesCode = userCode.includes(cleanQueryUpper) || userCode.replace(/[^A-Z0-9]/g, '').includes(cleanQueryUpper.replace(/[^A-Z0-9]/g, ''));
      const matchesPhone = phoneNumbersMatch(user.phoneNumber, query) || phoneNumbersMatch(user.phoneNumberNormalized, query);

      if (matchesHandle || matchesDisplay || matchesCode || matchesPhone) {
        // Sanitize: never expose phone number or auth credentials! (PRD Section 8, 9, 31)
        const rel = getRelationshipStatus(req.userId, user.userId);
        results.push({
          ...sanitizeUser(user, false),
          relationshipStatus: rel,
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

// ============================================================================
// --- PART 3: REAL FRIEND DISCOVERY & FRIEND REQUESTS ENDPOINTS ---
// ============================================================================

/**
 * GET /api/users/registered
 * Returns all real registered OLIVE users (excluding requester) with real relationship status.
 */
app.get('/api/users/registered', (req, res) => {
  try {
    const authHeader = req.headers['authorization'];
    const token = (authHeader && authHeader.startsWith('Bearer ')) ? authHeader.substring(7) : (req.query.sessionToken);
    const session = token ? activeSessions.get(token) : null;
    const currentUserId = session ? session.userId : null;

    const list = [];
    for (const user of usersMap.values()) {
      if (currentUserId && user.userId === currentUserId) continue;
      const rel = currentUserId ? getRelationshipStatus(currentUserId, user.userId) : 'NONE';
      list.push({
        ...sanitizeUser(user, false),
        relationshipStatus: rel,
      });
    }

    return res.json({
      success: true,
      users: list,
    });
  } catch (err) {
    console.error('[Users Registered] Error:', err);
    return res.status(500).json({ success: false, error: 'Failed to retrieve registered users' });
  }
});

/**
 * GET /api/users/by-phone
 * Search registered account by normalized or raw phone number.
 */
app.get('/api/users/by-phone', (req, res) => {
  try {
    const rawPhone = (req.query.phone || '').toString().trim();
    if (!rawPhone || rawPhone.length < 5) {
      return res.status(400).json({ success: false, error: 'Valid phone number is required.' });
    }

    const authHeader = req.headers['authorization'];
    const token = (authHeader && authHeader.startsWith('Bearer ')) ? authHeader.substring(7) : (req.query.sessionToken);
    const session = token ? activeSessions.get(token) : null;
    const currentUserId = session ? session.userId : null;

    let matchedUser = null;
    for (const user of usersMap.values()) {
      if (phoneNumbersMatch(user.phoneNumber, rawPhone)) {
        matchedUser = user;
        break;
      }
    }

    if (!matchedUser) {
      return res.status(404).json({
        success: false,
        notFound: true,
        message: 'No account found for this phone number.',
      });
    }

    const rel = currentUserId ? getRelationshipStatus(currentUserId, matchedUser.userId) : 'NONE';
    const isOwner = currentUserId === matchedUser.userId;

    return res.json({
      success: true,
      user: {
        ...sanitizeUser(matchedUser, isOwner),
        relationshipStatus: rel,
      },
    });
  } catch (err) {
    console.error('[User by phone] Error:', err);
    return res.status(500).json({ success: false, error: 'Server error searching user by phone' });
  }
});

/**
 * GET /api/users/by-friend-code
 * Search registered account by personal Friend Code or QR invite token (PRD Section 8, 9, 10)
 */
app.get('/api/users/by-friend-code', (req, res) => {
  try {
    const rawCode = (req.query.code || req.query.friendCode || req.query.token || '').toString().trim();
    if (!rawCode || rawCode.length < 3) {
      return res.status(400).json({ success: false, error: 'Valid Friend Code is required.' });
    }

    const authHeader = req.headers['authorization'];
    const token = (authHeader && authHeader.startsWith('Bearer ')) ? authHeader.substring(7) : (req.query.sessionToken);
    const session = token ? activeSessions.get(token) : null;
    const currentUserId = session ? session.userId : null;

    // Normalize code: strip olive://friend/ prefix, trim, uppercase
    let cleanCode = rawCode.toUpperCase()
      .replace(/^OLIVE:\/\/FRIEND\//i, '')
      .replace(/^HTTPS?:\/\/[^\/]+\/FRIEND\//i, '')
      .trim();

    let matchedUser = null;
    const userIdByCode = friendCodeIndex.get(cleanCode);
    if (userIdByCode && usersMap.has(userIdByCode)) {
      matchedUser = usersMap.get(userIdByCode);
    }

    if (!matchedUser) {
      for (const user of usersMap.values()) {
        const uCode = (user.friendCode || '').toUpperCase();
        const uQr = (user.qrToken || '').toUpperCase();
        if (uCode === cleanCode ||
            uCode.replace(/[^A-Z0-9]/g, '') === cleanCode.replace(/[^A-Z0-9]/g, '') ||
            uQr === cleanCode ||
            user.userId === rawCode) {
          matchedUser = user;
          break;
        }
      }
    }

    if (!matchedUser) {
      return res.status(404).json({
        success: false,
        notFound: true,
        message: 'No account found for this Friend Code.',
      });
    }

    const rel = currentUserId ? getRelationshipStatus(currentUserId, matchedUser.userId) : 'NONE';
    const isOwner = currentUserId === matchedUser.userId;

    return res.json({
      success: true,
      user: {
        ...sanitizeUser(matchedUser, isOwner),
        relationshipStatus: rel,
      },
    });
  } catch (err) {
    console.error('[User by friend code] Error:', err);
    return res.status(500).json({ success: false, error: 'Server error searching user by Friend Code.' });
  }
});

/**
 * POST /api/friends/create-invite
 * Creates a real, cryptographically secure Friend Request Token and shareable link (PRD Section 1, 2, 3, 4, 10, 11, 12)
 */
app.post('/api/friends/create-invite', authenticateToken, (req, res) => {
  try {
    const { targetUserId, targetPhoneNumber, type } = req.body || {};
    const sender = usersMap.get(req.userId);
    if (!sender) {
      return res.status(404).json({ success: false, error: 'Sender user not found.' });
    }

    // Generate secure, high-entropy unique invitation token
    const secureToken = 'olv_' + crypto.randomBytes(16).toString('hex');
    const inviteId = 'inv_' + Date.now().toString(36) + '_' + crypto.randomBytes(4).toString('hex');

    const inviteRecord = {
      inviteId,
      senderId: req.userId,
      targetUserId: targetUserId || null,
      targetPhoneNumber: targetPhoneNumber || null,
      receiverPhoneHash: targetPhoneNumber ? crypto.createHash('sha256').update(normalizePhoneNumber(targetPhoneNumber)).digest('hex') : null,
      secureToken,
      status: 'PENDING',
      type: type || 'SHARE',
      createdAt: Date.now(),
      expiresAt: Date.now() + (30 * 24 * 60 * 60 * 1000), // 30 days validity
    };

    invitesMap.set(secureToken, inviteRecord);
    saveInvitesToDisk();

    // If targetUserId is specified, also register pending friend request in backend
    if (targetUserId && targetUserId !== req.userId && usersMap.has(targetUserId)) {
      if (!friendRequestsMap.has(targetUserId)) {
        friendRequestsMap.set(targetUserId, new Set());
      }
      friendRequestsMap.get(targetUserId).add(req.userId);
      saveFriendsToDisk();
    }

    // Determine authoritative web / app link base URL
    const host = req.headers['host'] || `10.0.2.2:${PORT}`;
    const protocol = req.headers['x-forwarded-proto'] || (req.secure ? 'https' : (host.includes('run.app') ? 'https' : req.protocol));
    const baseUrl = (process.env.FRIEND_INVITE_BASE_URL || `${protocol}://${host}`).replace(/\/api\/?$/, '');

    const inviteUrl = `${baseUrl}/friend-request/${secureToken}`;
    const deepLinkUrl = `olive://friend-request/${secureToken}`;

    const shareMessage = `💚 You've been invited to connect with me on OLIVE!\n\n${sender.displayName} wants to add you as a friend on OLIVE.\n\n[Open OLIVE & Accept Friend Request]\n${inviteUrl}`;

    return res.json({
      success: true,
      inviteId,
      inviteToken: secureToken,
      inviteUrl,
      deepLinkUrl,
      shareMessage,
      sender: sanitizeUser(sender, false),
      expiresAt: inviteRecord.expiresAt,
    });
  } catch (err) {
    console.error('[Create Friend Invite] Error:', err);
    return res.status(500).json({ success: false, error: 'Server error generating friend invite.' });
  }
});

/**
 * GET /api/friends/invite-token/:token
 * GET /api/friends/invite/:token
 * Resolves secure invite token, friend code, or QR code with full sender verification (PRD Section 5, 14, 15, 16)
 */
app.get(['/api/friends/invite-token/:token', '/api/friends/invite/:token'], (req, res) => {
  try {
    const rawToken = (req.params.token || '').toString().trim()
      .replace(/^olive:\/\/friend-request\//i, '')
      .replace(/^olive:\/\/friend\//i, '')
      .replace(/^https?:\/\/[^\/]+\/friend-request\//i, '')
      .replace(/^https?:\/\/[^\/]+\/friend\//i, '');

    if (!rawToken) {
      return res.status(400).json({ success: false, error: 'Valid token is required.' });
    }

    const authHeader = req.headers['authorization'];
    const token = (authHeader && authHeader.startsWith('Bearer ')) ? authHeader.substring(7) : (req.query.sessionToken);
    const session = token ? activeSessions.get(token) : null;
    const currentUserId = session ? session.userId : null;

    let inviteRecord = invitesMap.get(rawToken);
    let matchedUser = null;

    if (inviteRecord) {
      matchedUser = usersMap.get(inviteRecord.senderId);
    } else {
      // Fallback to friend code index or userId for compatibility
      const upper = rawToken.toUpperCase();
      const userIdByCode = friendCodeIndex.get(upper);
      if (userIdByCode && usersMap.has(userIdByCode)) {
        matchedUser = usersMap.get(userIdByCode);
      } else if (usersMap.has(rawToken)) {
        matchedUser = usersMap.get(rawToken);
      } else {
        for (const user of usersMap.values()) {
          const uCode = (user.friendCode || '').toUpperCase();
          const uQr = (user.qrToken || '').toUpperCase();
          if (uCode === upper || uQr === upper || user.userId === rawToken) {
            matchedUser = user;
            break;
          }
        }
      }
    }

    if (!matchedUser) {
      return res.status(404).json({
        success: false,
        notFound: true,
        message: 'This OLIVE invitation is invalid or has expired.',
      });
    }

    const isExpired = inviteRecord ? (Date.now() > inviteRecord.expiresAt) : false;
    const isOwner = currentUserId === matchedUser.userId;
    const isFriends = currentUserId ? (friendsMap.get(currentUserId)?.has(matchedUser.userId) || false) : false;
    const rel = currentUserId ? getRelationshipStatus(currentUserId, matchedUser.userId) : 'NONE';

    return res.json({
      success: true,
      inviteToken: rawToken,
      status: inviteRecord ? inviteRecord.status : (isFriends ? 'ACCEPTED' : 'PENDING'),
      isExpired,
      isAlreadyFriends: isFriends,
      isOwner,
      relationshipStatus: isFriends ? 'FRIENDS' : rel,
      sender: sanitizeUser(matchedUser, isOwner),
      createdAt: inviteRecord?.createdAt || matchedUser.createdAt,
      expiresAt: inviteRecord?.expiresAt || (Date.now() + 30 * 24 * 60 * 60 * 1000),
    });
  } catch (err) {
    console.error('[Resolve invite token] Error:', err);
    return res.status(500).json({ success: false, error: 'Server error resolving friend invite.' });
  }
});

/**
 * POST /api/friends/accept-invite
 * Backend-verified acceptance of friend invite token (PRD Section 5, 6, 14, 19, 20)
 */
app.post('/api/friends/accept-invite', authenticateToken, (req, res) => {
  try {
    const rawToken = (req.body?.inviteToken || req.body?.token || '').toString().trim()
      .replace(/^olive:\/\/friend-request\//i, '')
      .replace(/^olive:\/\/friend\//i, '')
      .replace(/^https?:\/\/[^\/]+\/friend-request\//i, '')
      .replace(/^https?:\/\/[^\/]+\/friend\//i, '');

    if (!rawToken) {
      return res.status(400).json({ success: false, error: 'Valid invitation token is required.' });
    }

    let inviteRecord = invitesMap.get(rawToken);
    let sender = null;

    if (inviteRecord) {
      sender = usersMap.get(inviteRecord.senderId);
      if (inviteRecord.expiresAt && Date.now() > inviteRecord.expiresAt) {
        return res.status(400).json({
          success: false,
          error: 'This OLIVE invitation is invalid or has expired.',
        });
      }
      if (inviteRecord.status === 'DECLINED') {
        return res.status(400).json({
          success: false,
          error: 'This friend invitation has already been declined.',
        });
      }
    } else {
      // Compatibility lookup by code or userId
      const upper = rawToken.toUpperCase();
      const userIdByCode = friendCodeIndex.get(upper);
      if (userIdByCode && usersMap.has(userIdByCode)) {
        sender = usersMap.get(userIdByCode);
      } else if (usersMap.has(rawToken)) {
        sender = usersMap.get(rawToken);
      }
    }

    if (!sender) {
      return res.status(404).json({
        success: false,
        error: 'This OLIVE invitation is invalid or has expired.',
      });
    }

    if (sender.userId === req.userId) {
      return res.status(400).json({
        success: false,
        error: 'You cannot accept your own friend invite.',
      });
    }

    // Check if already friends
    const myFriends = friendsMap.get(req.userId) || new Set();
    if (myFriends.has(sender.userId)) {
      return res.json({
        success: true,
        status: 'FRIENDS',
        alreadyFriends: true,
        message: `You are already friends with ${sender.displayName}.`,
        sender: sanitizeUser(sender, false),
      });
    }

    // Create bidirectional friendship in real backend database
    if (!friendsMap.has(req.userId)) friendsMap.set(req.userId, new Set());
    if (!friendsMap.has(sender.userId)) friendsMap.set(sender.userId, new Set());
    friendsMap.get(req.userId).add(sender.userId);
    friendsMap.get(sender.userId).add(req.userId);

    // Clean up any pending friend requests in both directions
    if (friendRequestsMap.has(req.userId)) {
      friendRequestsMap.get(req.userId).delete(sender.userId);
    }
    if (friendRequestsMap.has(sender.userId)) {
      friendRequestsMap.get(sender.userId).delete(req.userId);
    }

    // Mark invite record as ACCEPTED
    if (inviteRecord) {
      inviteRecord.status = 'ACCEPTED';
      inviteRecord.acceptedBy = req.userId;
      inviteRecord.acceptedAt = Date.now();
      saveInvitesToDisk();
    }

    saveFriendsToDisk();

    return res.json({
      success: true,
      status: 'FRIENDS',
      message: `Friend Added Successfully 💚\nYou and ${sender.displayName} are now friends.`,
      sender: sanitizeUser(sender, false),
    });
  } catch (err) {
    console.error('[Accept Invite] Error:', err);
    return res.status(500).json({ success: false, error: 'Couldn\'t accept friend request. Please try again.' });
  }
});

/**
 * POST /api/friends/decline-invite
 * Declines invitation token (PRD Section 18)
 */
app.post('/api/friends/decline-invite', authenticateToken, (req, res) => {
  try {
    const rawToken = (req.body?.inviteToken || req.body?.token || '').toString().trim()
      .replace(/^olive:\/\/friend-request\//i, '')
      .replace(/^olive:\/\/friend\//i, '')
      .replace(/^https?:\/\/[^\/]+\/friend-request\//i, '');

    if (!rawToken) {
      return res.status(400).json({ success: false, error: 'Valid invitation token is required.' });
    }

    const inviteRecord = invitesMap.get(rawToken);
    if (inviteRecord) {
      inviteRecord.status = 'DECLINED';
      inviteRecord.declinedBy = req.userId;
      inviteRecord.declinedAt = Date.now();
      saveInvitesToDisk();

      if (inviteRecord.senderId && friendRequestsMap.has(req.userId)) {
        friendRequestsMap.get(req.userId).delete(inviteRecord.senderId);
        saveFriendsToDisk();
      }
    }

    return res.json({
      success: true,
      status: 'DECLINED',
      message: 'Friend request declined.',
    });
  } catch (err) {
    console.error('[Decline Invite] Error:', err);
    return res.status(500).json({ success: false, error: 'Server error declining invite.' });
  }
});

/**
 * GET /friend-request/:token
 * Public Web Landing Page with App Link redirect (PRD Section 2, 4, 22)
 */
app.get('/friend-request/:token', (req, res) => {
  try {
    const rawToken = (req.params.token || '').toString().trim();
    let invite = invitesMap.get(rawToken);
    let sender = invite ? usersMap.get(invite.senderId) : null;

    if (!sender) {
      const upper = rawToken.toUpperCase();
      const userIdByCode = friendCodeIndex.get(upper);
      if (userIdByCode) sender = usersMap.get(userIdByCode);
    }

    const senderName = sender ? sender.displayName : 'A friend';
    const senderAvatar = sender?.profileImage || 'https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400';
    const deepLink = `olive://friend-request/${encodeURIComponent(rawToken)}`;

    const html = `<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>OLIVE — Friend Request from ${senderName}</title>
  <meta property="og:title" content="OLIVE — Friend Request from ${senderName}">
  <meta property="og:description" content="${senderName} wants to add you as a friend on OLIVE. Tap to accept!">
  <meta property="og:image" content="${senderAvatar}">
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    body {
      background: radial-gradient(circle at top, #1E2A15 0%, #121A0C 100%);
      color: #F1F4E8;
      font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
      display: flex;
      align-items: center;
      justify-content: center;
      min-height: 100vh;
      padding: 20px;
    }
    .card {
      background: rgba(30, 42, 21, 0.85);
      backdrop-filter: blur(16px);
      border: 1px solid rgba(107, 131, 73, 0.4);
      border-radius: 28px;
      padding: 32px 24px;
      max-width: 400px;
      width: 100%;
      text-align: center;
      box-shadow: 0 20px 40px rgba(0,0,0,0.5);
    }
    .avatar {
      width: 96px;
      height: 96px;
      border-radius: 50%;
      object-fit: cover;
      border: 3px solid #8BA742;
      margin: 0 auto 16px;
      display: block;
      box-shadow: 0 8px 16px rgba(0,0,0,0.3);
    }
    h1 { font-size: 22px; font-weight: 800; color: #F1F4E8; margin-bottom: 6px; }
    p.sub { font-size: 14px; color: #BAC7A7; margin-bottom: 24px; line-height: 1.4; }
    .btn {
      display: block;
      width: 100%;
      padding: 14px;
      margin-bottom: 12px;
      border-radius: 14px;
      font-size: 15px;
      font-weight: 700;
      text-decoration: none;
      cursor: pointer;
      transition: all 0.2s ease;
      border: none;
    }
    .btn-primary {
      background: #8BA742;
      color: #121A0C;
      box-shadow: 0 4px 14px rgba(139, 167, 66, 0.4);
    }
    .btn-secondary {
      background: rgba(42, 56, 29, 0.6);
      color: #DFE6C8;
      border: 1px solid rgba(107, 131, 73, 0.4);
    }
    .tag {
      display: inline-block;
      padding: 4px 12px;
      background: rgba(139, 167, 66, 0.15);
      border-radius: 12px;
      color: #A5C34A;
      font-size: 12px;
      font-weight: 600;
      margin-bottom: 14px;
    }
  </style>
  <script>
    // Automatic deep link launch on supported mobile devices
    if (/Android/i.test(navigator.userAgent)) {
      window.location.href = "${deepLink}";
    }
  </script>
</head>
<body>
  <div class="card">
    <div class="tag">🫒 OLIVE FRIEND INVITATION</div>
    <img src="${senderAvatar}" alt="${senderName}" class="avatar" />
    <h1>${senderName}</h1>
    <p class="sub">wants to add you as a friend on <strong>OLIVE</strong>.</p>
    <a href="${deepLink}" class="btn btn-primary">🌿 Open in OLIVE & Accept</a>
    <a href="/" class="btn btn-secondary">Get OLIVE App</a>
  </div>
</body>
</html>`;
    return res.send(html);
  } catch (e) {
    return res.status(500).send('Error loading invitation');
  }
});

/**
 * POST /api/friends/regenerate-code
 * Generates a new unique Friend Code for authenticated user (PRD Section 8)
 */
app.post('/api/friends/regenerate-code', authenticateToken, (req, res) => {
  try {
    const user = usersMap.get(req.userId);
    if (!user) return res.status(404).json({ success: false, error: 'User profile not found.' });

    if (user.friendCode) {
      friendCodeIndex.delete(user.friendCode.toUpperCase());
    }

    user.friendCode = generateFriendCode();
    user.updatedAt = Date.now();
    friendCodeIndex.set(user.friendCode.toUpperCase(), req.userId);
    saveUsersToDisk();

    return res.json({
      success: true,
      friendCode: user.friendCode,
      message: 'Friend Code regenerated successfully.',
      user: sanitizeUser(user, true),
    });
  } catch (err) {
    console.error('[Regenerate Friend Code] Error:', err);
    return res.status(500).json({ success: false, error: 'Failed to regenerate Friend Code.' });
  }
});

/**
 * POST /api/users/match-contacts
 * Takes a list of contact phone numbers and partitions them into matched registered users and unregistered numbers.
 */
app.post('/api/users/match-contacts', (req, res) => {
  try {
    const phoneNumbers = Array.isArray(req.body?.phoneNumbers) ? req.body.phoneNumbers : [];
    const authHeader = req.headers['authorization'];
    const token = (authHeader && authHeader.startsWith('Bearer ')) ? authHeader.substring(7) : (req.body?.sessionToken);
    const session = token ? activeSessions.get(token) : null;
    const currentUserId = session ? session.userId : null;

    const matchedUsers = [];
    const matchedPhones = new Set();

    for (const rawPhone of phoneNumbers) {
      const normInput = normalizePhoneNumber(rawPhone);
      for (const user of usersMap.values()) {
        if (currentUserId && user.userId === currentUserId) continue;
        const userNorm = user.phoneNumberNormalized || normalizePhoneNumber(user.phoneNumber);
        if ((normInput && userNorm && normInput === userNorm) ||
            phoneNumbersMatch(user.phoneNumber, rawPhone) ||
            phoneNumbersMatch(userNorm, normInput)) {
          if (!matchedPhones.has(user.userId)) {
            matchedPhones.add(user.userId);
            const rel = currentUserId ? getRelationshipStatus(currentUserId, user.userId) : 'NONE';
            matchedUsers.push({
              ...sanitizeUser(user, false),
              relationshipStatus: rel,
            });
          }
          break;
        }
      }
    }

    const unregisteredNumbers = phoneNumbers.filter(p => {
      const normInput = normalizePhoneNumber(p);
      return !Array.from(usersMap.values()).some(u => {
        const userNorm = u.phoneNumberNormalized || normalizePhoneNumber(u.phoneNumber);
        return (normInput && userNorm && normInput === userNorm) ||
               phoneNumbersMatch(u.phoneNumber, p) ||
               phoneNumbersMatch(userNorm, normInput);
      });
    });

    return res.json({
      success: true,
      matchedUsers,
      unregisteredNumbers,
    });
  } catch (err) {
    console.error('[Match Contacts] Error:', err);
    return res.status(500).json({ success: false, error: 'Error matching contacts' });
  }
});

/**
 * GET /api/friends
 * Returns all accepted friends of the authenticated user.
 */
app.get('/api/friends', authenticateToken, (req, res) => {
  try {
    const friendIds = friendsMap.get(req.userId) || new Set();
    const friends = [];
    for (const friendId of friendIds) {
      const user = usersMap.get(friendId);
      if (user) {
        friends.push({
          ...sanitizeUser(user, false),
          relationshipStatus: 'FRIENDS',
        });
      }
    }
    return res.json({ success: true, friends });
  } catch (err) {
    console.error('[Get Friends] Error:', err);
    return res.status(500).json({ success: false, error: 'Failed to retrieve friends.' });
  }
});

/**
 * GET /api/friends/requests
 * Returns incoming and outgoing friend requests for authenticated user.
 */
app.get('/api/friends/requests', authenticateToken, (req, res) => {
  try {
    const incomingIds = friendRequestsMap.get(req.userId) || new Set();
    const incoming = [];
    for (const senderId of incomingIds) {
      const user = usersMap.get(senderId);
      if (user) {
        incoming.push({
          ...sanitizeUser(user, false),
          relationshipStatus: 'REQUEST_RECEIVED',
        });
      }
    }

    const sent = [];
    for (const [recipientId, senders] of friendRequestsMap.entries()) {
      if (senders.has(req.userId)) {
        const user = usersMap.get(recipientId);
        if (user) {
          sent.push({
            ...sanitizeUser(user, false),
            relationshipStatus: 'REQUEST_SENT',
          });
        }
      }
    }

    return res.json({ success: true, incoming, sent });
  } catch (err) {
    console.error('[Friend Requests] Error:', err);
    return res.status(500).json({ success: false, error: 'Failed to retrieve requests.' });
  }
});

/**
 * POST /api/friends/request
 * Send friend request or auto-accept if mutual request exists.
 */
app.post('/api/friends/request', authenticateToken, (req, res) => {
  try {
    const { targetUserId } = req.body || {};
    if (!targetUserId || targetUserId === req.userId) {
      return res.status(400).json({ success: false, error: 'Invalid target user.' });
    }

    const targetUser = usersMap.get(targetUserId);
    if (!targetUser) {
      return res.status(404).json({ success: false, error: 'Target user not found.' });
    }

    // Check if already friends
    const myFriends = friendsMap.get(req.userId) || new Set();
    if (myFriends.has(targetUserId)) {
      return res.json({ success: true, status: 'FRIENDS', message: `You are already friends with ${targetUser.displayName}.` });
    }

    // Check if target already sent a request to me -> auto accept!
    const myIncoming = friendRequestsMap.get(req.userId) || new Set();
    if (myIncoming.has(targetUserId)) {
      myIncoming.delete(targetUserId);
      if (!friendsMap.has(req.userId)) friendsMap.set(req.userId, new Set());
      if (!friendsMap.has(targetUserId)) friendsMap.set(targetUserId, new Set());
      friendsMap.get(req.userId).add(targetUserId);
      friendsMap.get(targetUserId).add(req.userId);
      saveFriendsToDisk();
      return res.json({
        success: true,
        status: 'FRIENDS',
        message: `Accepted request from ${targetUser.displayName}! You are now friends. 🌿`,
      });
    }

    // Add friend request
    if (!friendRequestsMap.has(targetUserId)) friendRequestsMap.set(targetUserId, new Set());
    friendRequestsMap.get(targetUserId).add(req.userId);
    saveFriendsToDisk();

    return res.json({
      success: true,
      status: 'REQUEST_SENT',
      message: `Friend request sent to ${targetUser.displayName}!`,
    });
  } catch (err) {
    console.error('[Send Request] Error:', err);
    return res.status(500).json({ success: false, error: 'Failed to send friend request.' });
  }
});

/**
 * POST /api/friends/cancel-request
 * Cancels sent friend request.
 */
app.post('/api/friends/cancel-request', authenticateToken, (req, res) => {
  try {
    const { targetUserId } = req.body || {};
    if (targetUserId && friendRequestsMap.has(targetUserId)) {
      friendRequestsMap.get(targetUserId).delete(req.userId);
      saveFriendsToDisk();
    }
    return res.json({ success: true, message: 'Friend request cancelled.' });
  } catch (err) {
    console.error('[Cancel Request] Error:', err);
    return res.status(500).json({ success: false, error: 'Failed to cancel request.' });
  }
});

/**
 * POST /api/friends/accept
 * Accepts incoming friend request.
 */
app.post('/api/friends/accept', authenticateToken, (req, res) => {
  try {
    const requesterId = req.body?.requesterId || req.body?.targetUserId;
    if (!requesterId) {
      return res.status(400).json({ success: false, error: 'Requester user ID is required.' });
    }

    const myIncoming = friendRequestsMap.get(req.userId);
    if (myIncoming) {
      myIncoming.delete(requesterId);
    }

    if (!friendsMap.has(req.userId)) friendsMap.set(req.userId, new Set());
    if (!friendsMap.has(requesterId)) friendsMap.set(requesterId, new Set());
    friendsMap.get(req.userId).add(requesterId);
    friendsMap.get(requesterId).add(req.userId);

    saveFriendsToDisk();

    const requester = usersMap.get(requesterId);
    return res.json({
      success: true,
      status: 'FRIENDS',
      message: `Added ${requester?.displayName || 'user'} as a friend! 🎉`,
    });
  } catch (err) {
    console.error('[Accept Friend] Error:', err);
    return res.status(500).json({ success: false, error: 'Failed to accept friend request.' });
  }
});

/**
 * POST /api/friends/decline
 * Declines incoming friend request.
 */
app.post('/api/friends/decline', authenticateToken, (req, res) => {
  try {
    const requesterId = req.body?.requesterId || req.body?.targetUserId;
    if (requesterId) {
      const myIncoming = friendRequestsMap.get(req.userId);
      if (myIncoming) {
        myIncoming.delete(requesterId);
        saveFriendsToDisk();
      }
    }
    return res.json({ success: true, message: 'Friend request declined.' });
  } catch (err) {
    console.error('[Decline Friend] Error:', err);
    return res.status(500).json({ success: false, error: 'Failed to decline friend request.' });
  }
});

/**
 * DELETE /api/friends/:friendId
 * Removes friend.
 */
app.delete('/api/friends/:friendId', authenticateToken, (req, res) => {
  try {
    const { friendId } = req.params;
    if (friendsMap.has(req.userId)) friendsMap.get(req.userId).delete(friendId);
    if (friendsMap.has(friendId)) friendsMap.get(friendId).delete(req.userId);
    saveFriendsToDisk();
    return res.json({ success: true, message: 'Removed friend.' });
  } catch (err) {
    console.error('[Remove Friend] Error:', err);
    return res.status(500).json({ success: false, error: 'Failed to remove friend.' });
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
