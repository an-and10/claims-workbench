import { Link, useLocation } from 'react-router';
import { describeDue, formatMoney } from '../utils/format.js';
import { MARKETS, STATUSES, TYPES } from '../utils/labels.js';

export function ClaimsTable({ claims, now }) {
  // Sent with each link, so the claim screen can come back to the same filters and page.
  const caseloadFilters = useLocation().search;

  return (
    <div className="table-scroll">
      <table>
        <thead>
          <tr>
            <th scope="col">Due</th>
            <th scope="col">Claim</th>
            <th scope="col">Claimant</th>
            <th scope="col">Type</th>
            <th scope="col">Market</th>
            <th scope="col">Status</th>
            <th scope="col" className="money">
              Outstanding
            </th>
          </tr>
        </thead>
        <tbody>
          {claims.map((claim) => (
            <tr key={claim.id}>
              <td className={claim.overdue ? 'overdue' : ''}>{describeDue(claim, now)}</td>
              <td>
                <Link to={`/claims/${claim.id}`} state={{ caseloadFilters }}>
                  {claim.claimNumber}
                </Link>
              </td>
              <td>{claim.claimantName}</td>
              <td>{TYPES[claim.type]}</td>
              <td>{MARKETS[claim.market]}</td>
              <td>{STATUSES[claim.status]}</td>
              <td className="money">{formatMoney(claim.outstanding)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
