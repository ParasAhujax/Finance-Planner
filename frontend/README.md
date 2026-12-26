# Finance Planner Frontend

Standalone Next.js 16 application for the Finance Planner API.

## What it provides

- Responsive dashboard with desktop sidebar and mobile layout
- Live balance, income, expense, accounts, and activity views
- Cash-flow visualisation using Recharts
- Account and transaction workflows with feedback, empty, loading, and error states
- Direct connection to the Spring API at `http://localhost:8080/api/v1` by default

## Start locally

1. Start the Spring backend from the repository's `backend` directory. PostgreSQL is optional because the default backend profile uses demo data.
2. In this directory, install dependencies and start the app:

```powershell
pnpm install
pnpm dev
```

3. Open `http://localhost:3000`.

To point at another backend, create `.env.local`:

```text
NEXT_PUBLIC_API_URL=http://localhost:8080/api/v1
```

## Commands

```powershell
pnpm dev
pnpm build
pnpm start
```
