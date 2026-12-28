# Arhitektura

Frontend (Angular na 4200) zove backend preko `/api`, a u razvoju `ng serve` proxy-ja zahteve na `localhost:8080`. Notifikacije idu preko WebSocket-a na `/ws`.

Backend je Spring Boot aplikacija. Kontroleri primaju HTTP zahteve, servisi rade logiku, repozitorijumi pristupaju PostgreSQL bazi. Slike se cuvaju u bazi kao `byte[]` i serviraju preko `/api/images/{id}`. Emailovi za verifikaciju i reset lozinke idu na SMTP (u razvoju localhost:1025).

## Auth

1. Registracija napravi korisnika i posalje email sa tokenom.
2. Verifikacija aktivira nalog.
3. Login vraca access JWT (15 min) i refresh token (30 dana, cuva se hashovan).
4. Frontend cuva tokene u localStorage i salje `Authorization: Bearer ...`.
5. Na 401 frontend proba refresh i ponavlja zahtev.
6. Ako se vec iskoriscen refresh token posalje opet, backend obrise sve tokene tog korisnika.

JWT ima `sub` (id korisnika) i `role` (`USER` ili `ADMIN`).

## Pretraga recepata

`POST /api/recipes/search` prima filtere, `RecipeSearchService` napravi upit preko `RecipeSpecifications` i onda u memoriji izracuna koje namirnice nedostaju i filtrira po `maxMissingIngredients`. Postoje i varijante za izabrane namirnice i za pantry korisnika.

## Pantry i liste kupovine

Pantry cuva namirnice korisnika sa kolicinom, jedinicom, rokom i brendom. Jednom dnevno scheduler pravi notifikaciju ako namirnica istice danas. Liste kupovine mogu da se prave rucno, kopiraju, arhiviraju ili naprave iz recepta. Scheduler svakih 30 sekundi salje podsetnik kad dodje vreme kupovine.

## Notifikacije

`NotificationService` snimi notifikaciju i publishuje event. Nakon commit-a transakcije salje se poruka preko STOMP-a na `/user/queue/notifications`. Klijent se konektuje na `/ws` sa JWT tokenom u STOMP headeru.

## Bezbednost

- Javno: `/api/auth/**`, `/error`, `/ws`, `GET /api/images/*`.
- `/api/admin/**` samo za ADMIN.
- Ostalo trazi prijavljenog korisnika.
- Korisnik moze da menja ili brise samo svoje podatke (proverava se u servisima ili preko `@PreAuthorize`).

## Konfiguracija

Glavni property-ji su u `back/src/main/resources/application.properties`:

- `spring.datasource.*` - baza
- `jwt.secret`, `jwt.access-ttl-ms` - JWT
- `app.refresh-ttl-days` - trajanje refresh tokena
- `spring.mail.*` - SMTP
- `app.pantry.expiry-cron` - dnevni pantry podsetnik
- `app.shopping.reminder-check-ms` - interval shopping podsetnika
