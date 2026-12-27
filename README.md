# CareConnect Web App

Full-stack intergenerational connection & mentorship sample built from [CareConnect_Project_Report.pdf](document/CareConnect_Project_Report.pdf).

> Connecting Generations. Creating Belonging.

## Stack

- **Frontend** (`frontend/`): React 18 + Vite (port `5173`, proxies `/api` → `:8080`)
- **Backend** (`backend/`): Spring Boot 3.5 REST API (port `8080`, calls Python service)
- **Python Service** (`python-service/`): FastAPI microservice (port `8001` — `/score` compatibility engine & `/scam-check` safety detector)

## Run All 3 Services

```bash
cd /home/sudhakar/Projects/careconnect
./scripts/run.sh start
```

Open **http://localhost:5173** and pick a demo account (`Meera`, `Arjun`, `Dr. Ananya Rao`, `Admin`).

## Run Checks / Build

```bash
./scripts/run.sh test
```

## Notes

- Sample uses in-memory seeded data in Spring Boot (ready to swap for PostgreSQL/JPA when upgrading features).
- Previous Android Kotlin/Compose prototype is preserved in git history (`2c9718c`).
