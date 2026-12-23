-- Made-up repairers for local use and demos. No real businesses.
INSERT INTO repairer (name, trade) VALUES
    ('Sample Motor Garage',      'MOTOR'),
    ('Example Body Shop',        'MOTOR'),
    ('Sample Building Repairs',  'PROPERTY'),
    ('Example Roofing',          'PROPERTY'),
    -- The simulated repairer refuses every message to this one, to show the Failed status.
    ('Always Fails Garage',      'MOTOR');
