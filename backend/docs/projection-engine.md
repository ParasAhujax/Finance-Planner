# Projection engine

Projection processing begins with event-specific impact identification. For `TransactionCreatedEvent`, the engine recalculates only the account and occurrence month; a transfer also recalculates its counterparty account/month. `monthly_financial_projections` stores actual income, expense, and transfer totals for one account/month plus calculation version and source event traceability.

The projection is a replace-from-source calculation, not an accumulated counter. It is therefore deterministic, safe to retry, and safe when an old transaction arrives after a month was reviewed. Future planning and forecast modules will extend this impact contract to ranges, planned amounts, variances, and downstream balance projections rather than triggering a full-model recalculation.
