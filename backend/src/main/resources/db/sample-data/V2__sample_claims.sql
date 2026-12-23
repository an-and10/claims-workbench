-- Made-up claims for local use and demos. No real people, vehicles or addresses.
-- ASSUMPTION: MARKET_1 to MARKET_6 are placeholders until Anand settles the market names.
-- Every date counts back from the moment this file runs.

CREATE TEMPORARY TABLE sample_claim (
    claim_number         varchar,
    type                 varchar,
    market               varchar,
    currency             varchar,
    estimated_cost       numeric,
    paid                 numeric,
    claimant_name        varchar,
    policy_number        varchar,
    incident_days_ago    integer,
    received_days_ago    numeric,
    incident_description varchar
) ON COMMIT DROP;

INSERT INTO sample_claim VALUES
    ('CLM-0001', 'MOTOR',    'MARKET_1', 'EUR',  1850.00,     0.00, 'Alex Sample',       'POL-0001',  1,  0.2, 'Rear bumper damaged while parked.'),
    ('CLM-0002', 'PROPERTY', 'MARKET_2', 'GBP',  4200.00,     0.00, 'Robin Example',     'POL-0002',  2,  0.5, 'Water leak under the kitchen sink.'),
    ('CLM-0003', 'MOTOR',    'MARKET_3', 'PLN',  9600.00,     0.00, 'Sam Placeholder',   'POL-0003',  3,  1.5, 'Windscreen cracked by a stone.'),
    ('CLM-0004', 'PROPERTY', 'MARKET_4', 'EUR', 12750.00,     0.00, 'Jordan Testcase',   'POL-0004',  5,  3,   'Roof tiles lost in a storm.'),
    ('CLM-0005', 'MOTOR',    'MARKET_5', 'SEK', 23500.00,     0.00, 'Taylor Demo',       'POL-0005',  1,  0.1, 'Side mirror and door scraped in a car park.'),
    ('CLM-0006', 'PROPERTY', 'MARKET_6', 'CHF',  3300.00,     0.00, 'Casey Sample',      'POL-0006',  2,  1,   'Balcony door broken in an attempted break-in.'),
    ('CLM-0007', 'MOTOR',    'MARKET_2', 'GBP',  5400.00,     0.00, 'Morgan Example',    'POL-0007',  6,  4,   'Collision at low speed on a roundabout.'),
    ('CLM-0008', 'PROPERTY', 'MARKET_1', 'EUR', 18900.00,     0.00, 'Riley Placeholder', 'POL-0008', 10,  9,   'Kitchen fire caused by an appliance.'),
    ('CLM-0009', 'MOTOR',    'MARKET_4', 'EUR', 14200.00,     0.00, 'Jamie Testcase',    'POL-0009', 15, 13,   'Front of the car damaged by a deer.'),
    ('CLM-0010', 'PROPERTY', 'MARKET_3', 'PLN',  7650.00,     0.00, 'Avery Demo',        'POL-0010', 17, 15,   'Burst pipe in the bathroom.'),
    ('CLM-0011', 'MOTOR',    'MARKET_6', 'CHF',  4180.00,     0.00, 'Quinn Sample',      'POL-0011', 26, 25,   'Car slid into a barrier on ice.'),
    ('CLM-0012', 'PROPERTY', 'MARKET_5', 'SEK',  9900.00,  6200.00, 'Drew Example',      'POL-0012', 52, 50,   'Cellar flooded after heavy rain.'),
    ('CLM-0013', 'MOTOR',    'MARKET_1', 'EUR',  2250.00,     0.00, 'Alex Sample',       'POL-0001',  4,  3,   'Headlight broken by falling debris.'),
    ('CLM-0014', 'PROPERTY', 'MARKET_2', 'GBP',  5600.00,     0.00, 'Charlie Testcase',  'POL-0014', 10,  8,   'Garden wall knocked down by a van.'),
    ('CLM-0015', 'MOTOR',    'MARKET_3', 'PLN', 27300.00,     0.00, 'Reese Demo',        'POL-0015', 13, 12,   'Rear collision at traffic lights.'),
    ('CLM-0016', 'PROPERTY', 'MARKET_4', 'EUR', 31400.00,     0.00, 'Skyler Sample',     'POL-0016', 21, 20,   'Ceiling collapsed after a leak upstairs.'),
    ('CLM-0017', 'MOTOR',    'MARKET_5', 'SEK', 16750.00,     0.00, 'Rowan Example',     'POL-0017',  9,  7,   'Tyre and wheel damaged by a pothole.'),
    ('CLM-0018', 'PROPERTY', 'MARKET_6', 'CHF', 22100.00,     0.00, 'Emery Placeholder', 'POL-0018', 33, 30,   'Lightning damaged the electrical system.'),
    ('CLM-0019', 'MOTOR',    'MARKET_2', 'GBP',  3950.00,  1500.00, 'Finley Testcase',   'POL-0019',  7,  6,   'Bonnet dented by hail.'),
    ('CLM-0020', 'PROPERTY', 'MARKET_1', 'EUR', 11200.00,  4000.00, 'Robin Example',     'POL-0002', 16, 14,   'Front window and frame broken by a tree branch.'),
    ('CLM-0021', 'MOTOR',    'MARKET_4', 'EUR', 19800.00,     0.00, 'Harper Demo',       'POL-0021', 24, 22,   'Car vandalised overnight.'),
    -- Paid is higher than the estimate on purpose: outstanding must stop at zero.
    ('CLM-0022', 'PROPERTY', 'MARKET_3', 'PLN',  8400.00,  8950.00, 'Kendall Sample',    'POL-0022', 36, 35,   'Floor damaged by a leaking washing machine.'),
    ('CLM-0023', 'MOTOR',    'MARKET_6', 'CHF',  5400.00,  2000.00, 'Logan Example',     'POL-0023', 11, 10,   'Side impact at a junction.'),
    ('CLM-0024', 'PROPERTY', 'MARKET_5', 'SEK',  2700.00,     0.00, 'Parker Placeholder', 'POL-0024',  8,  5,   'Damp patches on a bedroom wall.'),
    ('CLM-0025', 'MOTOR',    'MARKET_1', 'EUR',  6100.00,     0.00, 'Sage Testcase',     'POL-0025', 11,  9,   'Gearbox stopped working on the motorway.'),
    ('CLM-0026', 'PROPERTY', 'MARKET_2', 'GBP',  1450.00,     0.00, 'Blake Demo',        'POL-0026', 14, 12,   'Fence panels blown down.'),
    ('CLM-0027', 'MOTOR',    'MARKET_3', 'PLN', 12600.00, 12600.00, 'Hayden Sample',     'POL-0027', 61, 60,   'Rear door dented by another driver.'),
    ('CLM-0028', 'PROPERTY', 'MARKET_4', 'EUR',  5200.00,     0.00, 'Jules Example',     'POL-0028', 48, 45,   'Garage door damaged.'),
    ('CLM-0029', 'MOTOR',    'MARKET_5', 'SEK', 38700.00, 37250.00, 'Marlow Placeholder', 'POL-0029', 42, 40,   'Front bumper and radiator damaged in a collision.'),
    ('CLM-0030', 'PROPERTY', 'MARKET_6', 'CHF', 15300.00, 15300.00, 'Noel Testcase',     'POL-0030', 72, 70,   'Smoke damage from a fire next door.');

-- Status moves after a claim arrives as New. The last one gives the claim its current status.
CREATE TEMPORARY TABLE sample_move (
    claim_number varchar,
    days_ago     numeric,
    to_status    varchar,
    reason       varchar
) ON COMMIT DROP;

INSERT INTO sample_move VALUES
    ('CLM-0006',  0.5, 'IN_REVIEW', NULL),
    ('CLM-0007',  3,   'IN_REVIEW', NULL),
    ('CLM-0008',  8,   'IN_REVIEW', NULL),
    ('CLM-0009', 12,   'IN_REVIEW', NULL),
    ('CLM-0010', 14,   'IN_REVIEW', NULL),
    ('CLM-0010', 10,   'WAITING',   NULL),
    ('CLM-0010',  2,   'IN_REVIEW', NULL),
    ('CLM-0011', 24,   'IN_REVIEW', NULL),
    ('CLM-0011', 20,   'WAITING',   NULL),
    ('CLM-0011',  6,   'IN_REVIEW', NULL),
    ('CLM-0012', 49,   'IN_REVIEW', NULL),
    ('CLM-0012', 45,   'APPROVED',  NULL),
    ('CLM-0012', 20,   'CLOSED',    NULL),
    ('CLM-0012',  1,   'IN_REVIEW', 'The claimant reported more damage behind the cellar wall.'),
    ('CLM-0013',  2,   'IN_REVIEW', NULL),
    ('CLM-0013',  1,   'WAITING',   NULL),
    ('CLM-0014',  7,   'IN_REVIEW', NULL),
    ('CLM-0014',  5,   'WAITING',   NULL),
    ('CLM-0015', 11,   'IN_REVIEW', NULL),
    ('CLM-0015',  9,   'WAITING',   NULL),
    ('CLM-0016', 19,   'IN_REVIEW', NULL),
    ('CLM-0016', 15,   'WAITING',   NULL),
    ('CLM-0017',  6,   'IN_REVIEW', NULL),
    ('CLM-0017',  3,   'WAITING',   NULL),
    ('CLM-0018', 29,   'IN_REVIEW', NULL),
    ('CLM-0018', 25,   'WAITING',   NULL),
    ('CLM-0018', 18,   'IN_REVIEW', NULL),
    ('CLM-0018',  8,   'WAITING',   NULL),
    ('CLM-0019',  5,   'IN_REVIEW', NULL),
    ('CLM-0019',  2,   'APPROVED',  NULL),
    ('CLM-0020', 13,   'IN_REVIEW', NULL),
    ('CLM-0020',  8,   'APPROVED',  NULL),
    ('CLM-0021', 21,   'IN_REVIEW', NULL),
    ('CLM-0021', 12,   'APPROVED',  NULL),
    ('CLM-0022', 33,   'IN_REVIEW', NULL),
    ('CLM-0022', 30,   'WAITING',   NULL),
    ('CLM-0022', 24,   'IN_REVIEW', NULL),
    ('CLM-0022', 18,   'APPROVED',  NULL),
    ('CLM-0023',  9,   'IN_REVIEW', NULL),
    ('CLM-0023',  4,   'APPROVED',  NULL),
    ('CLM-0024',  4,   'IN_REVIEW', NULL),
    ('CLM-0024',  1,   'REJECTED',  'The damp built up over time, which the policy does not cover.'),
    ('CLM-0025',  8,   'IN_REVIEW', NULL),
    ('CLM-0025',  3.5, 'REJECTED',  'Mechanical breakdown is not covered by the policy.'),
    ('CLM-0026', 10,   'IN_REVIEW', NULL),
    ('CLM-0026',  0.5, 'REJECTED',  'Fences are excluded from storm cover.'),
    ('CLM-0027', 58,   'IN_REVIEW', NULL),
    ('CLM-0027', 50,   'APPROVED',  NULL),
    ('CLM-0027', 30,   'CLOSED',    NULL),
    ('CLM-0028', 44,   'IN_REVIEW', NULL),
    ('CLM-0028', 40,   'REJECTED',  'The damage was already there before the reported incident.'),
    ('CLM-0028', 38,   'CLOSED',    NULL),
    ('CLM-0029', 39,   'IN_REVIEW', NULL),
    ('CLM-0029', 36,   'WAITING',   NULL),
    ('CLM-0029', 30,   'IN_REVIEW', NULL),
    ('CLM-0029', 25,   'APPROVED',  NULL),
    ('CLM-0029', 15,   'CLOSED',    NULL),
    ('CLM-0030', 69,   'IN_REVIEW', NULL),
    ('CLM-0030', 64,   'REJECTED',  'No evidence of smoke damage was provided.'),
    ('CLM-0030', 62,   'CLOSED',    NULL),
    ('CLM-0030', 55,   'IN_REVIEW', 'The claimant sent photos of the smoke damage.'),
    ('CLM-0030', 50,   'APPROVED',  NULL),
    ('CLM-0030', 41,   'CLOSED',    NULL);

INSERT INTO adjuster (name) VALUES ('Sample Adjuster');

INSERT INTO claimant (name, email, phone)
SELECT claimant_name,
       lower(replace(claimant_name, ' ', '.')) || '@example.com',
       '000-000-' || lpad(row_number() OVER (ORDER BY min(claim_number))::text, 4, '0')
FROM sample_claim
GROUP BY claimant_name;

-- Yearly policies that started before every sample incident and are still valid.
INSERT INTO policy (policy_number, valid_from, valid_to)
SELECT policy_number, valid_from, valid_from + 364
FROM (
    SELECT DISTINCT policy_number,
           (now() AT TIME ZONE 'UTC')::date - 120 - 7 * right(policy_number, 4)::integer AS valid_from
    FROM sample_claim
) AS sample_policy
ORDER BY policy_number;

INSERT INTO claim (version, claim_number, type, market, status, status_since, received_at, incident_date,
                   incident_description, currency, estimated_cost, paid, policy_id, claimant_id, adjuster_id)
SELECT (SELECT count(*) FROM sample_move WHERE sample_move.claim_number = s.claim_number),
       s.claim_number,
       s.type,
       s.market,
       coalesce(last_move.to_status, 'NEW'),
       now() - coalesce(last_move.days_ago, s.received_days_ago) * interval '1 day',
       now() - s.received_days_ago * interval '1 day',
       (now() AT TIME ZONE 'UTC')::date - s.incident_days_ago,
       s.incident_description,
       s.currency,
       s.estimated_cost,
       s.paid,
       policy.id,
       claimant.id,
       adjuster.id
FROM sample_claim s
JOIN policy ON policy.policy_number = s.policy_number
JOIN claimant ON claimant.name = s.claimant_name
CROSS JOIN adjuster
LEFT JOIN LATERAL (
    SELECT to_status, days_ago
    FROM sample_move
    WHERE sample_move.claim_number = s.claim_number
    ORDER BY days_ago
    LIMIT 1
) AS last_move ON true
ORDER BY s.claim_number;

INSERT INTO motor_details (claim_id, vehicle_registration, vehicle_model)
SELECT claim.id, details.registration, details.model
FROM (VALUES
    ('CLM-0001', 'SAMPLE-01', 'Sample Hatchback'),
    ('CLM-0003', 'SAMPLE-03', 'Sample Estate'),
    ('CLM-0005', 'SAMPLE-05', 'Sample Saloon'),
    ('CLM-0007', 'SAMPLE-07', 'Sample Hatchback'),
    ('CLM-0009', 'SAMPLE-09', 'Sample Van'),
    ('CLM-0011', 'SAMPLE-11', 'Sample Estate'),
    ('CLM-0013', 'SAMPLE-01', 'Sample Hatchback'),
    ('CLM-0015', 'SAMPLE-15', 'Sample Saloon'),
    ('CLM-0017', 'SAMPLE-17', 'Sample Van'),
    ('CLM-0019', 'SAMPLE-19', 'Sample Convertible'),
    ('CLM-0021', 'SAMPLE-21', 'Sample Hatchback'),
    ('CLM-0023', 'SAMPLE-23', 'Sample Estate'),
    ('CLM-0025', 'SAMPLE-25', 'Sample Saloon'),
    ('CLM-0027', 'SAMPLE-27', 'Sample Van'),
    ('CLM-0029', 'SAMPLE-29', 'Sample Convertible')
) AS details (claim_number, registration, model)
JOIN claim USING (claim_number);

INSERT INTO property_details (claim_id, address, damage_type)
SELECT claim.id, details.address, details.damage_type
FROM (VALUES
    ('CLM-0002', '2 Sample Street, Exampletown',  'Water'),
    ('CLM-0004', '4 Sample Street, Exampletown',  'Storm'),
    ('CLM-0006', '6 Sample Street, Exampletown',  'Break-in'),
    ('CLM-0008', '8 Sample Street, Exampletown',  'Fire'),
    ('CLM-0010', '10 Sample Street, Exampletown', 'Water'),
    ('CLM-0012', '12 Sample Street, Exampletown', 'Flood'),
    ('CLM-0014', '14 Sample Street, Exampletown', 'Impact'),
    ('CLM-0016', '16 Sample Street, Exampletown', 'Water'),
    ('CLM-0018', '18 Sample Street, Exampletown', 'Lightning'),
    ('CLM-0020', '2 Sample Street, Exampletown',  'Impact'),
    ('CLM-0022', '22 Sample Street, Exampletown', 'Water'),
    ('CLM-0024', '24 Sample Street, Exampletown', 'Damp'),
    ('CLM-0026', '26 Sample Street, Exampletown', 'Storm'),
    ('CLM-0028', '28 Sample Street, Exampletown', 'Impact'),
    ('CLM-0030', '30 Sample Street, Exampletown', 'Smoke')
) AS details (claim_number, address, damage_type)
JOIN claim USING (claim_number);

INSERT INTO claim_event (claim_id, type, occurred_at, actor_name, summary)
SELECT id, 'CLAIM_RECEIVED', received_at, 'System', 'Claim received'
FROM claim
ORDER BY received_at;

-- "IN_REVIEW" is written as "In review" in the summary.
INSERT INTO claim_event (claim_id, type, occurred_at, actor_name, summary, reason)
SELECT claim.id,
       'STATUS_CHANGED',
       now() - move.days_ago * interval '1 day',
       adjuster.name,
       'Moved from ' || left(from_status, 1) || lower(replace(substr(from_status, 2), '_', ' '))
           || ' to ' || left(to_status, 1) || lower(replace(substr(to_status, 2), '_', ' ')),
       move.reason
FROM (
    SELECT *, lag(to_status, 1, 'NEW') OVER (PARTITION BY claim_number ORDER BY days_ago DESC) AS from_status
    FROM sample_move
) AS move
JOIN claim USING (claim_number)
JOIN adjuster ON adjuster.id = claim.adjuster_id
ORDER BY move.days_ago DESC;
