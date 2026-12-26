# ADR-003: Incremental rebuildable projections

Use event impact analysis to recalculate only affected account/month projections. Recompute each affected projection from authoritative data for idempotency, rather than maintaining mutable totals. The calculation version supports auditability and controlled rebuilds.
