# Razvoj

## Pokretanje

Potrebno je: Docker, Java 25, Maven, Node 22 i npm.

```bash
docker volume create dishcovery-db-data
docker compose up --build -d
```

Backend je na `http://localhost:8080`, baza na `localhost:5432`.

Frontend:

```bash
cd front
npm install
npm start
```

Otvara se na `http://localhost:4200` i proxy-ja `/api` i `/ws` na backend.

## Env

- `JWT_SECRET` - mora biti Base64 string, npr. `openssl rand -base64 32`.
- SMTP za emailove je na portu 1025. U razvoju pokreni Mailpit ili MailHog, inace ne mozes da vidis verifikacioni email.

## Baza

```bash
docker exec -it dishcovery-db psql -U postgres -d dishcovery
```

Demo nalozi: `nikola / nikola123` i `admin / admin123`.

## Testovi

```bash
cd back && ./mvnw test
cd front && npm test
```

CI je u `.github/workflows/ci.yml` i pokrece backend build + test, frontend build i proveru compose fajla.

## Konvencije

- Backend: controller pa service pa repository, DTO-ovi kao record, greske kroz `ResponseStatusException`.
- Frontend: standalone komponente, signals, API pozivi idu preko `core/` servisa, rute se lazy load-uju.
- Ne commitovati `.env` sa pravim tajnama.

## Ceste greske

- `JWT_SECRET` pukne pri startu - nije postavljen ili nije Base64.
- Nema emaila - nema SMTP servera na 1025.
- Login vraca 403 - email nije verifikovan.
- Notifikacije ne rade - proveri `/ws` proxy i token u connect headeru.
