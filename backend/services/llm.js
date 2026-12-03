const OpenAI = require('openai');
require('dotenv').config();

const ALLOWED_CATEGORIES = new Set(['refund', 'auto_renew', 'hidden_fee', 'cancellation']);
const ALLOWED_SEVERITIES = new Set(['low', 'medium', 'high']);

/**
 * Creates and configures the OpenAI / LLM client
 */
function getLlmClient() {
  const apiKey = process.env.LLM_API_KEY;

  if (!apiKey || apiKey === 'your-llm-api-key') {
    const error = new Error('LLM_API_KEY is not configured in environment variables.');
    error.status = 500;
    throw error;
  }

  // Detect Google Gemini API key format (often starts with AIza) or allow explicit base URL
  const isGemini = apiKey.startsWith('AIza');
  const baseURL =
    process.env.LLM_BASE_URL ||
    (isGemini ? 'https://generativelanguage.googleapis.com/v1beta/openai/' : undefined);

  return new OpenAI({
    apiKey,
    baseURL,
  });
}

function getModelName() {
  if (process.env.LLM_MODEL) {
    return process.env.LLM_MODEL;
  }
  const apiKey = process.env.LLM_API_KEY || '';
  if (apiKey.startsWith('AIza')) {
    return 'gemini-1.5-flash';
  }
  return 'gpt-4o-mini';
}

const SYSTEM_PROMPT = `You are a consumer legal risk analyst for PolicyDecode.
Analyze the provided Terms of Service, Privacy Policy, or checkout agreement text.
Extract consumer risk flags ONLY in the following four categories:
- 'refund': strict return windows, non-refundable policies, forfeiture of money.
- 'auto_renew': recurring subscriptions, automatic billing renewals without advance reminder.
- 'hidden_fee': unexpected extra charges, price increases during term, termination fees.
- 'cancellation': burdensome cancellation steps (e.g., must call phone during narrow hours, long notice required), instant forfeiture of pre-paid service.

CRITICAL RULES:
1. 'quote' MUST be an EXACT word-for-word verbatim quote directly from the text. DO NOT edit, summarize, or invent any quotes.
2. 'severity' MUST be exactly one of: 'low', 'medium', 'high'.
3. 'category' MUST be exactly one of: 'refund', 'auto_renew', 'hidden_fee', 'cancellation'.
4. 'title': short title (under 8 words).
5. 'explanation': plain language consumer impact, 1-2 lines.
6. For 'auto_renew' flags ONLY: add a number field 'trial_days' = number of days until the first automatic charge or renewal, if the text clearly states it (e.g. '1 month' = 30, '7 days' = 7, '1 year' = 365). If not clearly stated, use null. Never guess.
7. Return ONLY a valid JSON object with the format:
{
  "flags": [
    {
      "category": "refund | auto_renew | hidden_fee | cancellation",
      "severity": "low | medium | high",
      "title": "short title",
      "explanation": "plain language explanation",
      "quote": "verbatim text from policy",
      "trial_days": 30
    }
  ]
}
If no consumer risks are found, return:
{
  "flags": []
}
Output pure JSON ONLY. Do NOT include markdown code blocks, backticks, or any conversational text.`;

/**
 * Parses and validates LLM output JSON
 */
function parseLlmResponse(rawContent) {
  if (!rawContent || typeof rawContent !== 'string') {
    throw new Error('LLM returned an empty response.');
  }

  // Strip code fences if present (e.g. ```json ... ```)
  let cleaned = rawContent.trim();
  if (cleaned.startsWith('```')) {
    cleaned = cleaned.replace(/^```(?:json)?\s*/i, '').replace(/\s*```$/, '').trim();
  }

  let parsed;
  try {
    parsed = JSON.parse(cleaned);
  } catch (err) {
    throw new Error(`Invalid JSON syntax: ${err.message}`);
  }

  let flagsList = [];
  if (Array.isArray(parsed)) {
    flagsList = parsed;
  } else if (parsed && Array.isArray(parsed.flags)) {
    flagsList = parsed.flags;
  } else {
    throw new Error('JSON response does not contain a "flags" array.');
  }

  // Sanitize and validate flags
  const validatedFlags = flagsList
    .map((item) => {
      if (!item || typeof item !== 'object') return null;

      const category = String(item.category || '').toLowerCase().trim();
      const severity = String(item.severity || '').toLowerCase().trim();
      const title = String(item.title || '').trim();
      const explanation = String(item.explanation || '').trim();
      const quote = String(item.quote || '').trim();

      if (!ALLOWED_CATEGORIES.has(category)) return null;
      if (!ALLOWED_SEVERITIES.has(severity)) return null;
      if (!title || !explanation || !quote) return null;

      const td = Number(item.trial_days);
      const trial_days = category === 'auto_renew' && Number.isFinite(td) && td >= 1 && td <= 365 ? Math.round(td) : null;

      return {
        category,
        severity,
        title,
        explanation,
        quote,
        trial_days,
      };
    })
    .filter(Boolean);

  return validatedFlags;
}

function sleep(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

/**
 * Primary model first, then fallbacks (LLM_FALLBACK_MODELS, comma separated).
 */
function getModelList() {
  const primary = getModelName();
  const isGeminiUrl = (process.env.LLM_BASE_URL || '').includes('generativelanguage');
  const defaults = isGeminiUrl
    ? 'gemini-3.5-flash-lite,gemini-flash-lite-latest,gemini-flash-latest'
    : '';
  const fallbacks = (process.env.LLM_FALLBACK_MODELS || defaults)
    .split(',')
    .map((m) => m.trim())
    .filter(Boolean);
  return [primary, ...fallbacks.filter((m) => m !== primary)];
}

async function callModel(client, model, messages, jsonMode) {
  const params = { model, messages, temperature: 0.1 };
  if (jsonMode) {
    params.response_format = { type: 'json_object' };
  }
  const completion = await client.chat.completions.create(params);
  return completion.choices?.[0]?.message?.content || '';
}

/**
 * Calls LLM to analyze policy text. Retries on overload (429/500/503),
 * and falls back to other models if one is unavailable.
 */
async function analyzePolicyWithLlm(policyText) {
  const client = getLlmClient();
  const models = getModelList();

  const maxCharacters = 45000;
  const truncatedText =
    policyText.length > maxCharacters
      ? policyText.slice(0, maxCharacters) + '\n\n[Content truncated for analysis...]'
      : policyText;

  const messages = [
    { role: 'system', content: SYSTEM_PROMPT },
    {
      role: 'user',
      content: `Analyze the following policy text and extract consumer risk flags according to instructions:\n\n${truncatedText}`,
    },
  ];

  const tried = [];
  let lastError = null;

  for (const model of models) {
    let jsonMode = true;
    for (let attempt = 1; attempt <= 3; attempt++) {
      try {
        const raw = await callModel(client, model, messages, jsonMode);
        return parseLlmResponse(raw);
      } catch (err) {
        lastError = err;
        const status = err.status;
        tried.push(`${model}:${status || 'parse'}`);
        console.warn(
          `[PolicyDecode LLM] model=${model} attempt=${attempt} status=${status || 'n/a'} msg=${err.message} body=${JSON.stringify(err.error || {})}`
        );

        if (status === 401 || status === 403) {
          const authError = new Error(`LLM key rejected (status ${status}). Check LLM_API_KEY.`);
          authError.status = 502;
          throw authError;
        }
        if (status === 400 && jsonMode) {
          jsonMode = false; // some models reject response_format, retry without it
          continue;
        }
        if (status === 400 || status === 404) {
          break; // this model will not work, go to the next one
        }
        await sleep(1000 * attempt); // 429 / 500 / 503 / bad JSON: wait and retry
      }
    }
  }

  const error = new Error(
    `LLM analysis failed (tried ${tried.join(', ')}): ${lastError ? lastError.message : 'unknown error'}`
  );
  error.status = 502;
  throw error;
}

module.exports = {
  analyzePolicyWithLlm,
  parseLlmResponse,
  SYSTEM_PROMPT,
};
