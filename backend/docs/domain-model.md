# Domain model

An account is a ledger location with a type and an opening balance. Account types currently distinguish bank, credit-card, cash, investment, and liability accounts. `FinancialTransaction` captures an immutable financial occurrence: income, expense, or transfer.

An expense posted to a credit card is an `EXPENSE` on the credit-card account at its occurrence date. A later card payment is a `TRANSFER` from the bank account to the card account. This prevents a card payment being counted as another expense. `settlementDate` is retained as explicit timing metadata; it does not manufacture a second transaction.

No month is locked in this initial slice. Reconciliation will be a separate review-state module; its eventual state changes must create their own outbox events and cause impacted projections to be refreshed.
