# ADR-002: PostgreSQL transactional outbox

Persist domain events with source changes in the same PostgreSQL transaction. This eliminates the write-versus-publish gap and provides durable retry. PostgreSQL polling is sufficient before an external broker has a demonstrated need.
