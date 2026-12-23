import { describeDue, formatDate, formatMoney } from '../utils/format.js';
import { MARKETS, STATUSES, TYPES } from '../utils/labels.js';

export function ClaimDetails({ claim, now }) {
  const { claimant, policy, motorDetails, propertyDetails } = claim;

  return (
    <>
      <h1>
        {claim.claimNumber} {claimant.name}
      </h1>

      <ul className="claim-facts">
        <li>
          <strong>{STATUSES[claim.status]}</strong>
        </li>
        <li className={claim.overdue ? 'overdue' : ''}>{describeDue(claim, now)}</li>
        <li>{TYPES[claim.type]}</li>
        <li>{MARKETS[claim.market]}</li>
      </ul>

      <dl className="amounts">
        <Amount label="Outstanding" money={claim.outstanding} />
        <Amount label="Estimated" money={claim.estimatedCost} />
        <Amount label="Paid" money={claim.paid} />
      </dl>

      <div className="claim-sections">
        <section>
          <h2>Incident</h2>
          <p>{formatDate(claim.incidentDate)}</p>
          <p>{claim.incidentDescription}</p>
        </section>

        <section>
          <h2>Claimant</h2>
          <p>{claimant.name}</p>
          <p>{claimant.email}</p>
          <p>{claimant.phone}</p>
        </section>

        {motorDetails && (
          <section>
            <h2>Vehicle</h2>
            <p>{motorDetails.vehicleRegistration}</p>
            <p>{motorDetails.vehicleModel}</p>
          </section>
        )}

        {propertyDetails && (
          <section>
            <h2>Property</h2>
            <p>{propertyDetails.address}</p>
            <p>Damage type: {propertyDetails.damageType}</p>
          </section>
        )}

        <section>
          <h2>Policy</h2>
          <p>{policy.policyNumber}</p>
          <p>
            {formatDate(policy.validFrom)} to {formatDate(policy.validTo)}
          </p>
        </section>
      </div>
    </>
  );
}

function Amount({ label, money }) {
  return (
    <div>
      <dt>{label}</dt>
      <dd>{formatMoney(money)}</dd>
    </div>
  );
}
