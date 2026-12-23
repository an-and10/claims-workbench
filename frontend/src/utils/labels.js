export const STATUSES = {
  NEW: 'New',
  IN_REVIEW: 'In review',
  WAITING: 'Waiting',
  APPROVED: 'Approved',
  REJECTED: 'Rejected',
  CLOSED: 'Closed',
};

// The words on the button for each move, by the status it moves to.
const MOVES = {
  WAITING: 'Mark as waiting',
  APPROVED: 'Approve',
  REJECTED: 'Reject',
  CLOSED: 'Close claim',
};

// A move to "In review" is worded by the status it comes from.
const MOVES_TO_REVIEW = {
  NEW: 'Start review',
  WAITING: 'Resume review',
  CLOSED: 'Reopen',
};

export function getMoveLabel(fromStatus, toStatus) {
  return toStatus === 'IN_REVIEW' ? MOVES_TO_REVIEW[fromStatus] : MOVES[toStatus];
}

// How far a message to a repairer has come.
export const DELIVERY_STATUSES = {
  SENDING: 'Sending',
  SENT: 'Sent',
  FAILED:
    'Failed. The repairer did not get this message. You can send it again as a new message.',
};

export const TYPES = {
  MOTOR: 'Motor',
  PROPERTY: 'Property',
};

// ASSUMPTION: placeholder names until the real markets are settled.
export const MARKETS = {
  MARKET_1: 'Market 1',
  MARKET_2: 'Market 2',
  MARKET_3: 'Market 3',
  MARKET_4: 'Market 4',
  MARKET_5: 'Market 5',
  MARKET_6: 'Market 6',
};
