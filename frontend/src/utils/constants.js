// Every API address starts with this.
export const API_BASE_PATH = '/api';

// The paths in docs/api-contract.md. Add one here when a screen needs it.
export const API_PATHS = {
  CLAIMS: '/claims',
  CLAIM: (id) => `/claims/${id}`,
  CLAIM_HISTORY: (id) => `/claims/${id}/events`,
};

export const REQUEST_TIME_LIMIT = 10_000; // milliseconds
