# Finance Planner — Iteration and Change Log

This document records material code changes by project version. Version numbers are maintained in `build.gradle` and displayed in the web footer.

## Version 1.5 — 25 October 2026 — File-backed demo API and standard commands

**Reason:** Run the complete local application without assuming PostgreSQL or Docker is installed, and restore conventional Next.js commands.

**Changed files:** `application-demo.yml`, `demo/finance-data.json`, `DemoFinanceController.java`, profile annotations on PostgreSQL services/controllers, project READMEs, and frontend package metadata.

**What changed:** The default Spring profile is now `demo`. It disables database auto-configuration and serves accounts and transactions from the versioned JSON seed file. Create requests append to in-memory lists for the current session. The existing persistent JPA implementation remains enabled outside demo mode. npm was repaired to use the installed standard npm package, and the temporary batch frontend launcher was removed.

```yaml
spring:
  profiles:
    default: demo
```

**Why:** The frontend can now be tested immediately against a real HTTP API at `localhost:8080`, while the future PostgreSQL mode remains intact and explicit.

**Verification:** Backend started successfully on port 8080 and returned the seeded account and transaction data. `npm` now resolves normally (version 10.7.0).

**Next version (1.6):** Add durable PostgreSQL setup documentation, then test PostgreSQL profile startup and migration behaviour when a database is available.

## Version 1.4 — 24 October 2026 — Next.js frontend application

**Reason:** Replace the earlier static page with the requested full Next.js user experience, isolated as a frontend component.

**Changed files:** `D:\FrontEnd\app\page.tsx`, `D:\FrontEnd\app\globals.css`, `D:\FrontEnd\package.json`, `config/WebConfig.java`; the prior Spring static frontend files were removed.

**What changed:** Added a standalone Next.js App Router dashboard with responsive application navigation, account and transaction modals, summary cards, a cash-flow chart, account cards, activity feed, loading/empty/error states, and live calls to the Spring API. The backend now explicitly permits the development frontend origin.

```java
registry.addMapping("/api/**")
        .allowedOrigins("http://localhost:3000")
        .allowedMethods("GET", "POST");
```

**Why:** The frontend now has its own project boundary and can be developed, built, and deployed independently while retaining a controlled API connection.

**Next version (1.5):** Add API-driven monthly projections, filters, accessible form-level validation, and automated frontend interaction tests.

## Version 1.3.1 — 24 October 2026 — Local-run prerequisite correction

**Reason:** Keep local setup explicit and avoid assuming Docker is installed or wanted.

**Changed files:** `compose.yaml` (removed), `README.md`, `docs/frontend-components.md`, `build.gradle`, `static/index.html`

**What changed:** Removed the Docker Compose configuration and all Docker instructions. The project continues to require an already available PostgreSQL instance (local or hosted), configured using the existing environment variables. The project version and displayed web version now identify this correction.

```text
Start PostgreSQL and create a database named finance_planner,
or set DATABASE_URL, DATABASE_USERNAME, and DATABASE_PASSWORD.
```

**Why:** PostgreSQL was an existing backend dependency, while Docker was only an unconfirmed convenience. Future new installation requirements will be confirmed before they are introduced.

**Verification:** `gradle test --no-daemon` completed successfully with Temurin Java 21 and Gradle 8.14.3.

## Version 1.3 — 20 October 2026 — First connected frontend draft

**Reason:** Make the existing finance backend testable through a complete local browser workflow.

### Added frontend workspace

**Changed files:** `static/index.html`, `static/styles.css`, `static/app.js`

**What changed:** Added a responsive dashboard with account and transaction forms, summary metrics, an account overview, recent transaction table, handling for API errors, and refresh controls. Spring Boot serves these files directly at `/`.

```js
const [loadedAccounts, transactions] = await Promise.all([
  request("/accounts"), request("/transactions")
]);
```

**Why:** The browser loads the UI and current data from the same localhost service, avoiding a separate frontend server or cross-origin configuration.

### Connected read API

**Changed files:** `FinanceController.java`, `AccountService.java`, `TransactionService.java`, `AccountRepository.java`, `FinancialTransactionRepository.java`

**What changed:** Added `GET /api/v1/accounts` and `GET /api/v1/transactions`; the transaction response now contains its description. The activity endpoint returns the most recent 50 transactions.

```java
@GetMapping("/transactions")
public List<TransactionResponse> listTransactions() {
    return transactions.listRecent().stream().map(TransactionResponse::from).toList();
}
```

**Why:** A frontend needs persisted data to populate form choices and present recent activity; creation-only APIs were insufficient.

### Project version

**Changed file:** `build.gradle`

```gradle
version = '1.3.0-SNAPSHOT'
```

**Why:** Establishes the requested named project-version progression beginning with the delivered frontend iteration.

## Version 1.2 — 23 September 2026 — Backend transaction foundation

**Reason:** Establish the server-side financial domain before adding a UI.

**Implemented:** Spring Boot project structure, Flyway schema, accounts and financial transaction entities, service validation, REST creation endpoints, transactional outbox, and tests. This is the baseline observed before the Version 1.3 frontend work.

## Version 1.1 — 22 September 2026 — Initial project setup

**Reason:** Create the first runnable codebase and database design for the finance planner.

**Implemented:** Gradle wrapper, Java/Spring configuration, PostgreSQL connection settings, initial architecture and design documentation.

## Planned next iteration: Version 1.4

**Proposed focus:** Dashboard calculations and data management.

- Add account balances derived from opening balances and transactions.
- Expose monthly projection data and show income/expense summary charts.
- Add filtering by account and date range.
- Add automated controller tests for the new read endpoints and browser-facing error cases.

Version 1.4 will be logged here with its date, affected code, implementation snippets, and rationale when work begins.
