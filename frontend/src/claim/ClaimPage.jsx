import { Link, useLocation, useParams } from 'react-router';
import { useLoad } from '../hooks/useLoad.js';
import { useStatusChange } from '../hooks/useStatusChange.js';
import { API_PATHS } from '../utils/constants.js';
import { formatTime } from '../utils/format.js';
import { ClaimDetails } from './ClaimDetails.jsx';
import { ClaimFacts } from './ClaimFacts.jsx';
import { ClaimHistory } from './ClaimHistory.jsx';
import { ClaimMessages } from './ClaimMessages.jsx';
import { LoadError } from './LoadError.jsx';
import { StatusChange } from './StatusChange.jsx';

export function ClaimPage() {
  const { id } = useParams();
  // The caseload sends its filters and page with the link. A direct link has none.
  const caseloadFilters = useLocation().state?.caseloadFilters || '';

  return (
    <>
      <Link className="back" to={`/${caseloadFilters}`}>
        Back to caseload
      </Link>
      {/* The key starts again for each claim, so the previous claim is never shown. */}
      <Claim key={id} id={id} />
    </>
  );
}

function Claim({ id }) {
  // Loaded separately, so one can fail without hiding the other.
  const claim = useLoad(API_PATHS.CLAIM(id));
  const history = useLoad(API_PATHS.CLAIM_HISTORY(id));

  function reload() {
    claim.reload();
    history.reload();
  }

  const statusChange = useStatusChange(id, reload);

  function refresh() {
    statusChange.clearResult();
    reload();
  }

  if (claim.error?.code === 'NOT_FOUND') {
    return (
      <>
        <h1>Claim</h1>
        <p className="error" role="alert">
          {claim.error.message}
        </p>
      </>
    );
  }

  return (
    <>
      {claim.error && <LoadError title="We could not load this claim." name="claim" result={claim} />}

      <div className="summary">
        <h1>{claim.data ? `${claim.data.claimNumber} ${claim.data.claimant.name}` : 'Claim'}</h1>
        <p role="status">
          {claim.loading && <span>{claim.data ? 'Updating...' : 'Loading claim...'}</span>}
        </p>
        {claim.data && (
          <p>
            Updated {formatTime(claim.updatedAt)} <button onClick={refresh}>Refresh</button>
          </p>
        )}
      </div>

      {claim.data && (
        <>
          <ClaimFacts claim={claim.data} now={claim.updatedAt} />
          <StatusChange claim={claim.data} loading={claim.loading} statusChange={statusChange} />
          <ClaimDetails claim={claim.data} />
        </>
      )}
      <ClaimHistory history={history} />
      <ClaimMessages claimId={id} reloadHistory={history.reload} />
    </>
  );
}
