# Finance Planner

Finance Planner is a full-stack personal-finance dashboard. It lets a user create accounts, record income, expenses, and transfers, and view balance, activity, and cash-flow summaries.

This monorepo keeps the two deployable applications together:

- `frontend/` — Next.js dashboard (TypeScript and Recharts).
- `backend/` — Spring Boot 3 finance API (Java 21), with a file-backed demo profile and an optional PostgreSQL/Neon profile.

## Start locally

Prerequisites: Java 21, Node.js 20+ and pnpm. PostgreSQL is optional in demo mode.

1. Start the API from one terminal. Demo mode is the default and loads local sample data:

   ```powershell
   cd backend
   .\gradlew.bat bootRun
   ```

2. Start the dashboard from a second terminal:

   ```powershell
   cd frontend
   pnpm install
   pnpm dev
   ```

3. Visit `http://localhost:3000`. The frontend calls `http://localhost:8080/api/v1` by default.

To use a different API URL, add `frontend/.env.local`:

```text
NEXT_PUBLIC_API_URL=http://localhost:8080/api/v1
```

## Database mode

For PostgreSQL (including Neon), set `SPRING_PROFILES_ACTIVE=postgres` plus `DATABASE_URL`, `DATABASE_USERNAME`, and `DATABASE_PASSWORD` before starting the backend. Flyway applies the schema migration in `backend/src/main/resources/db/migration`.

## Useful commands

```powershell
# Backend
cd backend
.\gradlew.bat test

# Frontend
cd frontend
pnpm build
```

## Deployment note

The `frontend` folder can be deployed to Vercel with `frontend` selected as the project root and `NEXT_PUBLIC_API_URL` set to the public API URL. The Spring Boot backend needs a Java container/service host (for example Render, Railway, Fly.io, or a container platform) and, in database mode, a managed PostgreSQL instance; it is not a direct fit for Vercel's serverless functions.

See [backend documentation](backend/docs/architecture.md) and the [frontend guide](frontend/README.md) for component-level details.
