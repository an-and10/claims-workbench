import { describeDue } from '../utils/format.js';
import { MARKETS, STATUSES, TYPES } from '../utils/labels.js';

export function ClaimFacts({ claim, now }) {
  return (
    <ul className="claim-facts">
      <li>
        <strong>{STATUSES[claim.status]}</strong>
      </li>
      <li className={claim.overdue ? 'overdue' : ''}>{describeDue(claim, now)}</li>
      <li>{TYPES[claim.type]}</li>
      <li>{MARKETS[claim.market]}</li>
    </ul>
  );
}
