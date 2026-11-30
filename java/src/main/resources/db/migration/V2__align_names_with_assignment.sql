-- Keep identifiers unquoted so SQL can use the spelling from the assignment directly.
ALTER TABLE time_deposits RENAME TO timeDeposits;
ALTER TABLE timeDeposits RENAME COLUMN plan_type TO planType;
ALTER TABLE withdrawals RENAME COLUMN time_deposit_id TO timeDepositId;
