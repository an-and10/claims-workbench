-- All money is INR.
UPDATE claim SET currency = 'INR';

ALTER TABLE claim
    ALTER COLUMN currency SET DEFAULT 'INR',
    DROP CONSTRAINT claim_currency_format,
    ADD CONSTRAINT claim_currency_inr CHECK (currency = 'INR');
