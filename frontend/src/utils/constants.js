// Every API address starts with this.
export const API_BASE_PATH = '/api';

// The paths in docs/api-contract.md. Add one here when a screen needs it.
export const API_PATHS = {
  CLAIMS: '/claims',
  CLAIM: (id) => `/claims/${id}`,
  CLAIM_HISTORY: (id) => `/claims/${id}/events`,
  STATUS_CHANGES: (id) => `/claims/${id}/status-changes`,
  LIABILITY_SUMMARY: '/liability-summary',
  MESSAGES: (id) => `/claims/${id}/messages`,
  REPAIRERS: '/repairers',
};

export const REQUEST_TIME_LIMIT = 10_000; // milliseconds
export const DOUBLE_CLICK_TIME = 800; // milliseconds
export const MESSAGE_CHECK_TIME = 10_000; // milliseconds

// After these errors, what was sent may or may not have been saved.
export const NOT_CONFIRMED = ['TIMED_OUT', 'NO_CONNECTION', 'UNREADABLE_REPLY'];
