# Transactional outbox

`TransactionService.create` saves `financial_transactions` and `outbox_events` in one Spring transaction. The event payload is a typed `TransactionCreatedEvent` schema encoded as JSONB and carries the transaction identifiers, financial dates, type, amount, and correlation ID. The outbox row supplies event identity, aggregate/version metadata, causation metadata, lifecycle timestamps, retry count, and error detail.

The dispatcher uses PostgreSQL `FOR UPDATE SKIP LOCKED` to let multiple application instances claim independent pending rows. It processes a row and its read-model update in one transaction; failure reschedules the row with bounded exponential delay. Consumers must continue to be idempotent: projection recalculation replaces one account/month read model from source transactions instead of incrementing it.

The current poller is intentionally broker-free. A later broker relay may consume the same outbox schema without changing write semantics.
