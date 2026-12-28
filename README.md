# Dishcovery
Fullstack recipe search app

# Running

```bash
# Backend (API + database), from the project root
docker compose up --build -d
```

> first time before running run: `docker volume create dishcovery-db-data`

```bash
# Frontend, from the front directory
cd front
npm install
npm start
```

> Backend requires `JWT_SECRET` in the environment (Base64-encoded secret),
> and a local SMTP server (e.g. Mailpit/MailHog) on port 1025 for verification/reset emails.

# Za pisanje query-ja
> docker exec -it dishcovery-db psql -U postgres -d dishcovery

# Dokumentacija

Detaljna dokumentacija koda se nalazi u [`docs/`](docs/README.md):

- [Arhitektura sistema](docs/architecture.md)
- [Backend (Spring Boot)](docs/backend.md)
- [HTTP API referenca](docs/api.md)
- [Baza podataka](docs/database.md)
- [Frontend (Angular)](docs/frontend.md)
- [Razvoj, testovi i CI](docs/development.md)
