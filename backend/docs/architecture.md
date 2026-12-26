# Architecture

The service is a modular monolith. Java packages represent architectural modules; deployment remains one Spring Boot application and one PostgreSQL database. A module follows `api/controller -> application -> domain -> infrastructure`. Controllers only translate HTTP. Application services own transaction boundaries. JPA repositories provide persistence access but do not make domain decisions.

Authoritative financial facts are accounts and financial transactions. Planning rules, planned events, investments, adjustments, reconciliation, and their projections will enter as independent modules rather than being folded into the transaction module. Materialized projections are explicitly derived and rebuildable.

Money is `BigDecimal` in Java and `NUMERIC(19,2)` in PostgreSQL. Dates of financial occurrence are `LocalDate`; persistence/audit/event lifecycle timestamps are `Instant`/`TIMESTAMPTZ`.
