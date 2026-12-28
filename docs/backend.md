# Backend

Ulazna tacka je `DishcoveryApplication` u `back/src/main/java/rs/ac/uns/ftn/dishcovery/`.

## Paketi

- `controllers/` - REST kontroleri
- `services/` - logika
- `repositories/` - Spring Data repozitorijumi i `RecipeSpecifications`
- `models/` - JPA entiteti
- `dto/` - request i response objekti
- `enums/` - enum tipovi
- `security/` - JWT filter, security config, WebSocket auth
- `config/` - WebSocket i scheduler konfiguracija
- `events/` - `NotificationCreatedEvent`

## Servisi

| Servis | Sta radi |
| --- | --- |
| `AuthService` | registracija, verifikacija, login, refresh, logout, reset lozinke |
| `CurrentUserService` | vadi UUID ulogovanog korisnika iz `Principal`-a |
| `UserService` | profil, lokacija, profilna slika, brisanje korisnika |
| `LocationService` | pravi ili nalazi lokaciju (drzava, region, grad) |
| `LocationCoordinatesService` | admin postavlja lat/lon |
| `ImageService` | upload, metadata i brisanje slika |
| `RecipeService` | kartice, liste recepata, lajkovi, istorija, brisanje |
| `RecipeSearchService` | filteri pretrage i nedostajuce namirnice |
| `RecipeEditorService` | kreiranje i izmena recepta |
| `RecipeDetailsService` | detalji recepta |
| `RecipeCardMapper`, `RecipeDetailsMapper` | mapiranje u DTO |
| `RecipeRatingService` | ocene 1-5 |
| `RecipeDiscussionService` | komentari i slike |
| `RecipeFilterService` | opcije za filtere |
| `RecipeMapService` | tacke za mapu |
| `PantryService` | pantry CRUD i dnevni podsetnik |
| `ShoppingListService` | liste kupovine i stavke |
| `ShoppingListReminderService`, `ShoppingListReminderScheduler` | podsetnici za kupovinu |
| `NotificationService` | notifikacije |
| `ReportService`, `ReportContentService` | prijave i obrada prijava |
| `AdditionRequestService` | zahtevi za nove kategorije |
| `HomeStatsService` | brojaci za home |
| `EmailService` | slanje emailova |
| `IngredientService` i ostali `*Service` za sifarnike | CRUD za kategorije |

## Scheduleri

- `PantryService.sendExpiryReminders` - svaki dan u ponoc (zona `Europe/Belgrade`), salje notifikaciju za namirnice kojima istice rok.
- `ShoppingListReminderScheduler` - na startu i svakih 30 sekundi salje podsetnike za liste kojima je vreme kupovine proslo.
- Notifikacije se salju preko WebSocket-a tek posle commit-a (`@TransactionalEventListener(AFTER_COMMIT)`).

## WebSocket

- Endpoint `/ws`, dozvoljen origin `http://localhost:4200`.
- Broker na `/queue`, user prefix `/user`.
- Klijent mora poslati `Authorization: Bearer <jwt>` u STOMP CONNECT.
- Dozvoljena je samo pretplata na `/user/queue/notifications`.

## Testovi

- `RecepiesApplicationTests` - context load.
- `RecipeSearchServiceTests` - unit testovi za pretragu.
- Testovi koriste H2 u PostgreSQL modu.

## Poznati problemi

- Duplirani DTO-ovi: `RecipeCardPage` i `RecipeCardResponse` postoje u `dto/` i `dto/recipe/`, a `AdditionRequestResponse` u `dto/admin/` i `dto/request/`.
- Frontend `CategoryApi` zove `/api/admin/*` za sifarnike, pa obican korisnik ne moze da ih ucita. Trebalo bi koristiti `/api/recipe-filters`.
- `ddl-auto=update` i `show-sql=true` su ukljuceni i kroz Docker. Za produkciju bi trebale migracije.
- `data.sql` se izvrsava pri svakom startu, ali je idempotentan.
