import { API_BASE_PATH, REQUEST_TIME_LIMIT } from '../utils/constants.js';

// Used when the API itself sent no error. They have the same shape as an API error.
const TIMED_OUT = {
  code: 'TIMED_OUT',
  message: 'The server took too long to answer. Please try again.',
  fieldErrors: [],
};
const NO_CONNECTION = {
  code: 'NO_CONNECTION',
  message: 'We could not reach the server. Check your connection and try again.',
  fieldErrors: [],
};
const UNREADABLE_REPLY = {
  code: 'UNREADABLE_REPLY',
  message: 'Something went wrong on our side. Please try again.',
  fieldErrors: [],
};

// Returns the data, or throws an error with { code, message, fieldErrors }.
export async function getJson(path) {
  const response = await sendRequest(path);
  const body = parseJson(response.text);

  if (response.ok && body) return body;
  if (body?.code) throw body; // The API explained what went wrong.
  throw UNREADABLE_REPLY;
}

async function sendRequest(path) {
  try {
    const response = await fetch(API_BASE_PATH + path, {
      signal: AbortSignal.timeout(REQUEST_TIME_LIMIT),
    });
    return { ok: response.ok, text: await response.text() };
  } catch (error) {
    throw error.name === 'TimeoutError' ? TIMED_OUT : NO_CONNECTION;
  }
}

function parseJson(text) {
  try {
    return JSON.parse(text);
  } catch {
    return null;
  }
}
