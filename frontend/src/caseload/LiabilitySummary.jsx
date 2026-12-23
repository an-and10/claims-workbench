import { formatMoney } from '../utils/format.js';

// What the whole caseload may still cost. "liability" is what useLoad returned.
export function LiabilitySummary({ liability }) {
  const { data, error, loading, reload } = liability;

  if (error) {
    return (
      <div className="liability" role="alert">
        <p>We could not load the outstanding total. {error.message}</p>
        <button disabled={loading} onClick={reload}>
          Try again
        </button>
      </div>
    );
  }

  return (
    <div className="liability">
      <p>
        Outstanding, whole caseload: {data ? <Total summary={data} /> : 'Loading...'}
      </p>
    </div>
  );
}

function Total({ summary }) {
  const { outstanding, approvedPart, currency } = summary;

  return (
    <>
      <strong>{formatMoney({ amount: outstanding, currency })}</strong> (approved{' '}
      {formatMoney({ amount: approvedPart, currency })})
    </>
  );
}
