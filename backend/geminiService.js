/**
 * 🌟 Olive Gemini AI Backend Service
 *
 * Provides secure, backend-mediated access to Google AI Studio Gemini API.
 * - API Key is managed exclusively server-side via process.env.GEMINI_API_KEY
 * - The secret key is NEVER leaked in logs, client responses, error objects, or URLs.
 * - Supports official Google AI Studio Gemini models with automatic resilience/failover.
 * - Does NOT intercept or generate user-to-user chat messages.
 */

const GEMINI_API_BASE = 'https://generativelanguage.googleapis.com/v1beta';

// Modern supported models (gemini-3.1-flash-lite-preview with fallback to gemini-3.8-flash)
const PRIMARY_MODEL = 'gemini-3.1-flash-lite-preview';
const FALLBACK_MODEL = 'gemini-3.8-flash';

/**
 * Returns whether GEMINI_API_KEY is configured on the backend
 */
function isConfigured() {
  const key = process.env.GEMINI_API_KEY;
  return typeof key === 'string' && key.trim().length > 10;
}

/**
 * Strips any occurrence of the API key from a string or error message
 */
function sanitizeMessage(str) {
  if (!str || typeof str !== 'string') return '';
  const key = process.env.GEMINI_API_KEY;
  if (key && key.length > 5) {
    return str.split(key).join('[REDACTED_API_KEY]');
  }
  return str;
}

/**
 * Call Gemini API using a specific model
 */
async function callGeminiApi(modelName, contents, systemInstruction = null, config = {}) {
  const apiKey = (process.env.GEMINI_API_KEY || '').trim();
  if (!apiKey) {
    return {
      success: false,
      statusCode: 503,
      error: 'GEMINI_API_KEY is not configured on the backend server.',
      model: modelName,
    };
  }

  const endpoint = `${GEMINI_API_BASE}/models/${modelName}:generateContent`;

  const requestBody = {
    contents,
  };

  if (systemInstruction) {
    requestBody.systemInstruction = {
      parts: [{ text: systemInstruction }],
    };
  }

  if (config.temperature !== undefined || config.maxOutputTokens !== undefined) {
    requestBody.generationConfig = {};
    if (config.temperature !== undefined) requestBody.generationConfig.temperature = config.temperature;
    if (config.maxOutputTokens !== undefined) requestBody.generationConfig.maxOutputTokens = config.maxOutputTokens;
  }

  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), config.timeoutMs || 25000);

  try {
    const response = await fetch(endpoint, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'x-goog-api-key': apiKey, // Secure header - never put in URL query params
      },
      body: JSON.stringify(requestBody),
      signal: controller.signal,
    });

    clearTimeout(timeoutId);

    const responseText = await response.text();
    let data;
    try {
      data = JSON.parse(responseText);
    } catch (e) {
      return {
        success: false,
        statusCode: response.status,
        error: 'Failed to parse Gemini API response.',
        model: modelName,
      };
    }

    if (!response.ok) {
      const code = data?.error?.code || response.status;
      const status = data?.error?.status || '';
      const rawMessage = data?.error?.message || response.statusText || 'Gemini API error';
      const cleanMessage = sanitizeMessage(rawMessage);

      // Provide human-friendly, secure error classification
      let userError = cleanMessage;
      if (code === 403 || code === 400 && cleanMessage.toLowerCase().includes('api_key')) {
        userError = 'Invalid or unauthorized Gemini API key configured on backend.';
      } else if (code === 429 || status === 'RESOURCE_EXHAUSTED') {
        userError = 'Gemini API rate limit or quota exceeded. Please try again shortly.';
      } else if (code === 503 || status === 'UNAVAILABLE') {
        userError = 'Gemini model is temporarily experiencing high demand. Please try again shortly.';
      }

      return {
        success: false,
        statusCode: code,
        status,
        error: userError,
        model: modelName,
      };
    }

    // Extract text from candidates
    const candidate = data.candidates?.[0];
    const parts = candidate?.content?.parts || [];
    const text = parts.map(p => p.text || '').join('').trim();

    return {
      success: true,
      statusCode: 200,
      text,
      model: modelName,
      finishReason: candidate?.finishReason || 'STOP',
      usageMetadata: data.usageMetadata || null,
    };
  } catch (err) {
    clearTimeout(timeoutId);
    if (err.name === 'AbortError') {
      return {
        success: false,
        statusCode: 504,
        error: 'Gemini API request timed out.',
        model: modelName,
      };
    }
    return {
      success: false,
      statusCode: 500,
      error: sanitizeMessage(err.message || 'Network error connecting to Gemini API.'),
      model: modelName,
    };
  }
}

/**
 * Generate content with automatic model fallback
 */
async function generateContent({ prompt, systemInstruction, model, maxTokens, temperature }) {
  if (!prompt || typeof prompt !== 'string' || !prompt.trim()) {
    return {
      success: false,
      statusCode: 400,
      error: 'Prompt text is required.',
    };
  }

  const selectedModel = model || PRIMARY_MODEL;
  const contents = [
    {
      parts: [{ text: prompt.trim() }],
    },
  ];

  const config = {
    maxOutputTokens: maxTokens || 1024,
    temperature: temperature !== undefined ? temperature : 0.7,
  };

  // Attempt with primary model
  let result = await callGeminiApi(selectedModel, contents, systemInstruction, config);

  // If primary model encountered 503 (high demand) or 404 (model not found), attempt fallback model
  if (!result.success && (result.statusCode === 503 || result.statusCode === 404) && selectedModel !== FALLBACK_MODEL) {
    console.warn(`[Gemini Service] Model ${selectedModel} returned ${result.statusCode}, falling back to ${FALLBACK_MODEL}`);
    result = await callGeminiApi(FALLBACK_MODEL, contents, systemInstruction, config);
  }

  return result;
}

/**
 * Verifies backend access to Gemini API using a lightweight ping
 */
async function testConnection() {
  if (!isConfigured()) {
    return {
      success: false,
      configured: false,
      error: 'GEMINI_API_KEY environment variable is not configured.',
    };
  }

  const result = await generateContent({
    prompt: 'Reply with the single word: OK',
    maxTokens: 64,
    temperature: 0.1,
  });

  return {
    success: result.success,
    configured: true,
    model: result.model || PRIMARY_MODEL,
    reply: result.text || null,
    error: result.error || null,
  };
}

module.exports = {
  isConfigured,
  generateContent,
  testConnection,
  PRIMARY_MODEL,
  FALLBACK_MODEL,
};
