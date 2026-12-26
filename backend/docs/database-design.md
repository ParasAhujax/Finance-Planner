# Database design

Flyway owns schema evolution; Hibernate validates it. Constraints enforce nonnegative account opening balances, positive transaction amounts, valid account/transaction states, and valid transfer topology. Indexes are aligned with projection reads: account plus occurrence date, settlement date lookup, outbox lifecycle polling, and account/month projection lookup.

`monthly_financial_projections` is not a source of truth. It can be deleted and rebuilt from source facts when calculation logic changes. Finite database values are stored as stable strings and guarded by database check constraints. Each corresponding Java enum has an explicit persisted value plus `fromValue`; JPA `AttributeConverter`s perform the translation. This avoids ordinal persistence and makes accepted persisted values deliberate.
