const ONE_DAY = 24 * 60 * 60 * 1000;

const amountFormat = new Intl.NumberFormat('en-GB', { minimumFractionDigits: 2 });

// The amount stays a string, so no precision is lost: "31400.00" becomes "INR 31,400.00".
export function formatMoney({ amount, currency }) {
  return `${currency} ${amountFormat.format(amount)}`;
}

export function formatTime(date) {
  return date.toLocaleTimeString('en-GB', { hour: '2-digit', minute: '2-digit' });
}

// For a date without a time, such as "2026-12-08". UTC keeps it on the same day everywhere.
export function formatDate(date) {
  return new Date(date).toLocaleDateString('en-GB', { dateStyle: 'medium', timeZone: 'UTC' });
}

// For a date with a time, shown in the adjuster's own time zone.
export function formatDateTime(date) {
  return new Date(date).toLocaleString('en-GB', { dateStyle: 'medium', timeStyle: 'short' });
}

// The API decides if a claim is overdue. This only puts the time into words.
export function describeDue(claim, now) {
  if (!claim.dueAt) return 'No due date';

  const days = Math.floor(Math.abs(new Date(claim.dueAt) - now) / ONE_DAY);
  let length = `${days} days`;
  if (days === 0) length = 'less than a day';
  if (days === 1) length = '1 day';

  return claim.overdue ? `Overdue by ${length}` : `Due in ${length}`;
}
