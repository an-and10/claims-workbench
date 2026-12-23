import { getMoveLabel } from '../utils/labels.js';

// The buttons that move a claim to its next status. "statusChange" is what useStatusChange returned.
export function StatusChange({ claim, loading, statusChange }) {
  const { sending, result, changeStatus } = statusChange;

  return (
    <section className="status-change">
      <div className="moves">
        <h2>Next step</h2>
        {claim.allowedMoves.map((move) => (
          <button
            key={move.toStatus}
            // Also while loading, because the claim on the page is about to be replaced.
            disabled={sending || loading}
            onClick={() => changeStatus(move.toStatus, claim.version)}
          >
            {getMoveLabel(claim.status, move.toStatus)}
          </button>
        ))}
        <p role="status">
          {sending && 'Saving...'}
          {result?.saved && result.message}
        </p>
      </div>

      {result && !result.saved && (
        <p className="error" role="alert">
          {result.message}
        </p>
      )}
    </section>
  );
}
