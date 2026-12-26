# Finance Planner — Components and Operation

**Project version:** 1.5  
**Last updated:** 25 October 2026

## Purpose

Finance Planner uses a Spring Boot API for recording financial accounts and movements and a standalone Next.js frontend in `D:\FrontEnd`. The frontend runs at `localhost:3000` during development and calls the API at `localhost:8080`.

## Main components

| Component | Location | Responsibility |
|---|---|---|
| Finance dashboard | `D:\FrontEnd\app\page.tsx` | Provides a Next.js dashboard with account and transaction modals, summary cards, charts, account overview, and transaction activity. |
| Visual design | `D:\FrontEnd\app\globals.css` | Supplies responsive application-shell layout, form states, typography, cards, chart, modal, desktop, and mobile styling. |
| API-origin policy | `config/WebConfig.java` | Allows the Next.js development origin (`http://localhost:3000`) to call the finance API. |
| REST controller | `controllers/FinanceController.java` | Accepts and returns JSON for `/api/v1/accounts` and `/api/v1/transactions`. Validates incoming request bodies. |
| Account service | `services/account/AccountService.java` | Creates an account, lists active accounts, and resolves a required account. |
| Transaction service | `services/transaction/TransactionService.java` | Creates valid transactions, checks transfer rules, emits an outbox event, and lists recent transactions. |
| Repositories | `repository/*Repository.java` | Provides Spring Data database access; account results are name-sorted and the activity feed is limited to the newest 50 rows. |
| PostgreSQL + Flyway | `resources/db/migration` | Stores the financial records and creates tables/indexes through versioned migrations. |

## Request flow

```text
Next.js browser form → page.tsx fetch() → FinanceController → service validation/business rules
→ repository → PostgreSQL
→ JSON response → app.js re-fetches dashboard data → rendered UI
```

When a transaction is created, the transaction service stores both the transaction and an outbox event in the same database transaction. The outbox dispatcher can subsequently update monthly projections without making the browser wait.

## API used by the frontend

| Method | Endpoint | Use |
|---|---|---|
| `GET` | `/api/v1/accounts` | Loads active accounts for the overview and form choices. |
| `POST` | `/api/v1/accounts` | Creates an account. |
| `GET` | `/api/v1/transactions` | Loads up to 50 newest transactions. |
| `POST` | `/api/v1/transactions` | Creates income, expense, or transfer records. |

## Run locally

1. From the backend project root, run `./gradlew bootRun` in a Bash-compatible terminal (Java 21 is required). The application starts with file-backed demo data by default.
2. From `D:\FrontEnd`, run `npm run dev`.
3. To use PostgreSQL later, activate the `postgres` profile and supply `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD`.
4. Visit [http://localhost:3000](http://localhost:3000).

The API is available under `http://localhost:8080/api/v1`. Run `gradlew.bat test` to execute the backend tests.

## Current first-draft scope

The current UI is focused on the backend features that exist today: account creation, transaction recording, activity viewing, and a cash-flow visualisation calculated from the returned transactions. In default demo mode, records are seeded from `resources/demo/finance-data.json`; new demo records last until restart. Monthly projections, authentication, account editing/archiving, budgets, and persistent balance projections are future work rather than simulated functionality.
