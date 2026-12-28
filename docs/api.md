# API

Base URL je `http://localhost:8080`. Frontend zove preko `/api`.

## Auth

Javno je `/api/auth/**`, `/ws`, `GET /api/images/{id}`. Sve ostalo trazi header `Authorization: Bearer <token>`. `/api/admin/**` trazi ADMIN rolu.

Tokeni:

- access JWT traje 15 minuta
- refresh token traje 30 dana i rotira se pri svakom refresh-u

### `/api/auth`

| Metod | Putanja | Telo | Opis |
| --- | --- | --- | --- |
| POST | `/register` | `username`, `email`, `password`, `country`, `region?`, `city?` | pravi korisnika i salje verifikacioni email, `409` ako postoji |
| GET | `/verify-email?token=` | - | aktivira nalog, vraca `204` |
| POST | `/login` | `login`, `password` | vraca `accessToken` i `refreshToken`, `401` ili `403` |
| POST | `/refresh` | `refreshToken` | vraca novi par tokena |
| POST | `/logout` | `refreshToken` | revokuje token |
| POST | `/forgot-password` | `email` | salje reset link, uvek `204` |
| POST | `/reset-password` | `token`, `newPassword` | menja lozinku |

## Korisnici `/api/users`

| Metod | Putanja | Opis |
| --- | --- | --- |
| GET | `/` | svi korisnici, samo ADMIN |
| GET | `/{id}` | jedan korisnik |
| PUT | `/{id}` | izmena profila, vlasnik ili ADMIN |
| PUT | `/{id}/location` | menja lokaciju (`country`, `region`, `city`) |
| DELETE | `/{id}` | brise korisnika, vlasnik ili ADMIN |
| PUT | `/{id}/profile-picture` | multipart `file` |
| DELETE | `/{id}/profile-picture` | brise profilnu sliku |

## Slike `/api/images`

| Metod | Putanja | Opis |
| --- | --- | --- |
| POST | `/` | upload slike, multipart `file`, max 5 MB |
| GET | `/{id}` | vraca sliku |
| GET | `/{id}/metadata` | vraca metadata |
| DELETE | `/{id}` | brise sliku, ADMIN |

## Recepti `/api/recipes`

| Metod | Putanja | Opis |
| --- | --- | --- |
| POST | `/` | pravi recept |
| PUT | `/{recipeId}` | menja recept, samo autor |
| DELETE | `/{recipeId}` | brise recept, autor ili ADMIN |
| GET | `/{recipeId}` | detalji recepta |
| POST | `/search` | pretraga sa filterima |
| POST | `/search/ingredients` | pretraga po izabranim namirnicama |
| GET | `/search/pantry` | pretraga po pantry-ju (`maxMissing`, `page`, `size`) |
| GET | `/newest` | najnoviji (`page`, `size`) |
| GET | `/popular` | najpopularniji |
| GET | `/ready-to-cook` | recepti za koje imas namirnice |
| GET | `/user/{userId}` | recepti autora |
| GET | `/liked` | lajkovani recepti |
| GET | `/recently-viewed` | skoro gledani |
| PUT | `/{recipeId}/like` | `{ "liked": true }` |
| POST | `/{recipeId}/recently-viewed` | belezi pregled |

### Filteri za `/search`

Polja: `name`, `minPrepTime`, `minPrepTimeUnit`, `maxPrepTime`, `maxPrepTimeUnit`, `dishTypeIds`, `dietIds`, `mealTypeIds`, `preparationTypeIds`, `excludedAllergenIds`, `usePantry`, `availableIngredientIds`, `maxMissingIngredients`, `page`, `size`.

`usePantry` i `availableIngredientIds` ne mogu zajedno. `size` je 1-100.

### Telo za kreiranje recepta

Polja: `name`, `description`, `portions`, `prepTime`, `prepVideo`, `dishTypeId`, `mealTypeIds`, `dietIds`, `ingredients` (`name`, `brand`, `quantity`, `unitId`), `steps` (`title`, `description`, `preparationTypeId`, `duration`, `photoIds`), `imageIds`, `coverImageId`, `country`, `region`, `city`, `originalRecipeId`, `modifyDescription`.

Vazi: 1-10 slika i cover mora biti medju njima, korak moze imati do 5 slika, nepoznat sastojak se sam kreira.

## Komentari i ocene `/api/recipes/{recipeId}`

| Metod | Putanja | Opis |
| --- | --- | --- |
| GET | `/rating` | vraca `average`, `count`, `userRating` |
| PUT | `/rating` | `{ "value": 1..5 }` |
| GET | `/comments?sort=newest\|oldest` | lista komentara |
| POST | `/comments` | multipart, deo `comment` (JSON) i `photos` (do 6) |
| PUT | `/comments/{commentId}` | menja komentar, samo autor |
| DELETE | `/comments/{commentId}` | soft delete |

## Filteri `/api/recipe-filters`

`GET /` vraca `dishTypes`, `diets`, `mealTypes`, `preparationTypes`, `allergens`, `measuringUnits`.

## Sastojci `/api/ingredients`

- `GET /` - svi sastojci
- `GET /?name=` - pretraga za autocomplete

## Pantry `/api/pantry`

| Metod | Putanja | Opis |
| --- | --- | --- |
| GET | `/ingredients?name=` | pretraga namirnica |
| GET | `/` | moje stavke |
| POST | `/` | dodaje stavku (`ingredientId`, `quantity`, `unitId`, `expiryDate`, `brand`) |
| PUT | `/{id}` | menja stavku |
| DELETE | `/{id}` | brise stavku |

## Liste kupovine `/api/shopping-lists`

| Metod | Putanja | Opis |
| --- | --- | --- |
| POST | `/` | pravi listu |
| POST | `/from-recipe` | pravi listu iz recepta |
| GET | `/` | moje liste, opciono `?archived=true` |
| GET | `/{listId}` | jedna lista |
| PUT | `/{listId}` | menja listu |
| POST | `/{listId}/items` | dodaje stavku |
| PUT | `/{listId}/items/{itemId}` | menja stavku |
| DELETE | `/{listId}/items/{itemId}` | brise stavku |
| PATCH | `/{listId}/items/{itemId}/bought` | `{ "bought": true }` |
| PATCH | `/{listId}/items/bought` | sve kupljeno |
| POST | `/{listId}/copy` | kopira listu |
| PATCH | `/{listId}/reactivate` | vraca iz arhive |
| PATCH | `/{listId}/archive` | arhivira |

Za `/from-recipe` telo ima `recipeId`, `portions`, `selection` (`SELECTED`, `MISSING`, `ALL`), `recipeIngredientIds`, i tacno jedno od `listId` ili `newList`.

## Notifikacije `/api/notifications`

- `GET /` - moje notifikacije
- `GET /unread-count` - broj neprocitanih
- `PUT /{id}` - `{ "seen": true }`

Notifikacije stizu i preko WebSocket-a na `/user/queue/notifications`.

## Izvestaji

| Metod | Putanja | Opis |
| --- | --- | --- |
| POST | `/api/reports` | prijava sadrzaja, `reason`, `reportType` (`RECIPE`, `REVIEW_COMMENT`, `IMAGE`, `USER`) i jedan ID cilja |
| GET | `/api/reports/mine` | moji izvestaji |
| PATCH | `/api/reports/{id}/withdraw` | povlacenje izvestaja |
| GET | `/api/admin/reports` | novi izvestaji, ADMIN |
| PATCH | `/api/admin/reports/{id}/review` | `{ "decision": "ACCEPTED" }` ili `REJECTED`, ADMIN |

## Zahtevi za kategorije

- `POST /api/addition-requests` - korisnik trazi novu kategoriju (`proposedName`, `explanation`, `requestType`)
- `GET /api/admin/addition-requests` - pending zahtevi, ADMIN
- `POST /api/admin/addition-requests/{id}/approve` - odobri, ADMIN
- `POST /api/admin/addition-requests/{id}/reject` - odbij, ADMIN

## Admin sifarnici

Svaki ima `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `DELETE /{id}` i trazi ADMIN:

- `/api/admin/allergens`
- `/api/admin/diets`
- `/api/admin/dish-types`
- `/api/admin/meal-types`
- `/api/admin/preparation-types` (ima i `timeRequired`)
- `/api/admin/ingredient-categories`

Ostalo:

- `GET /api/measuring-units` - merne jedinice
- `PUT /api/admin/locations/{id}/coordinates` - ADMIN, `latitude` i `longitude`

## Home

- `GET /api/home/stats` - `pantryCount`, `savedCount`, `readyCount`
- `GET /api/home/map` - tacke za mapu recepata
