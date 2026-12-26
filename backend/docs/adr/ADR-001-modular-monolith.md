# ADR-001: Modular monolith

Use one Spring Boot deployment with explicit packages/modules. Financial invariants and event writes need local transactions today; a distributed boundary would add operational cost without an independent scaling requirement. Module boundaries preserve a later extraction path.
