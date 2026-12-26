CREATE TABLE accounts (
  id UUID PRIMARY KEY, name VARCHAR(120) NOT NULL, account_type VARCHAR(30) NOT NULL,
  currency CHAR(3) NOT NULL, opening_balance NUMERIC(19,2) NOT NULL, active BOOLEAN NOT NULL DEFAULT TRUE,
  version BIGINT NOT NULL DEFAULT 0, created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL,
  CONSTRAINT ck_accounts_type CHECK (account_type IN ('BANK','CREDIT_CARD','CASH','INVESTMENT','LIABILITY')),
  CONSTRAINT ck_accounts_opening_balance CHECK (opening_balance >= 0)
);
CREATE UNIQUE INDEX ux_accounts_name_currency ON accounts (name, currency);

CREATE TABLE financial_transactions (
  id UUID PRIMARY KEY, transaction_type VARCHAR(30) NOT NULL, account_id UUID NOT NULL REFERENCES accounts(id),
  counterparty_account_id UUID REFERENCES accounts(id), amount NUMERIC(19,2) NOT NULL,
  occurrence_date DATE NOT NULL, settlement_date DATE, description VARCHAR(500), correlation_id UUID NOT NULL,
  version BIGINT NOT NULL DEFAULT 0, created_at TIMESTAMPTZ NOT NULL, updated_at TIMESTAMPTZ NOT NULL,
  CONSTRAINT ck_transactions_type CHECK (transaction_type IN ('INCOME','EXPENSE','TRANSFER')),
  CONSTRAINT ck_transactions_amount CHECK (amount > 0),
  CONSTRAINT ck_transfer_counterparty CHECK ((transaction_type = 'TRANSFER' AND counterparty_account_id IS NOT NULL AND account_id <> counterparty_account_id) OR (transaction_type <> 'TRANSFER' AND counterparty_account_id IS NULL))
);
CREATE INDEX ix_transactions_account_occurrence ON financial_transactions (account_id, occurrence_date);
CREATE INDEX ix_transactions_settlement ON financial_transactions (settlement_date) WHERE settlement_date IS NOT NULL;

CREATE TABLE outbox_events (
  id UUID PRIMARY KEY, event_type VARCHAR(100) NOT NULL, aggregate_type VARCHAR(100) NOT NULL, aggregate_id UUID NOT NULL,
  aggregate_version BIGINT NOT NULL, payload JSONB NOT NULL, status VARCHAR(20) NOT NULL, retry_count INTEGER NOT NULL DEFAULT 0,
  occurred_at TIMESTAMPTZ NOT NULL, available_at TIMESTAMPTZ NOT NULL, processed_at TIMESTAMPTZ, locked_at TIMESTAMPTZ,
  error_detail TEXT, correlation_id UUID NOT NULL, causation_id UUID,
  CONSTRAINT ck_outbox_status CHECK (status IN ('PENDING','PROCESSING','PROCESSED','FAILED'))
);
CREATE INDEX ix_outbox_dispatch ON outbox_events (status, available_at, occurred_at);

CREATE TABLE monthly_financial_projections (
  id UUID PRIMARY KEY, account_id UUID NOT NULL REFERENCES accounts(id), period_start DATE NOT NULL,
  actual_income NUMERIC(19,2) NOT NULL, actual_expense NUMERIC(19,2) NOT NULL, actual_transfers NUMERIC(19,2) NOT NULL,
  calculation_version VARCHAR(50) NOT NULL, source_event_id UUID, calculated_at TIMESTAMPTZ NOT NULL,
  version BIGINT NOT NULL DEFAULT 0, CONSTRAINT ux_projection_account_period UNIQUE (account_id, period_start)
);
CREATE INDEX ix_projection_period ON monthly_financial_projections (period_start);
