import { formatDate, formatMoney } from '../utils/format.js';

export function ClaimDetails({ claim }) {
  const { claimant, policy, motorDetails, propertyDetails } = claim;

  return (
    <>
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
