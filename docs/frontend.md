# Frontend

Angular 22, standalone komponente, signals, Angular Material, Tailwind 4, Leaflet za mapu i STOMP za notifikacije. Kod je u `front/src/app`.

## Pokretanje

```bash
cd front
npm install
npm start      # localhost:4200
npm run build  # dist
npm test       # Vitest
```

Proxy za `/api` i `/ws` na `localhost:8080` je u `front/proxy.conf.json`.

## Struktura

- `core/` - API servisi, tipovi, guardovi, auth i notifikacije
- `features/` - stranice po funkcionalnosti
- `layout/` - main layout, navbar, footer
- `shared/ui/` - male zajednicke komponente (inputi, dugmad, recipe card, dijalog)

## Rute

| Putanja | Sta je | Zastita |
| --- | --- | --- |
| `/auth/**` | welcome, login, signup, email i lozinka stranice | `guestGuard` |
| `/home` | home sa mapom | - |
| `/search` | pretraga recepata | `authGuard` |
| `/recipe/new`, `/recipe/:id/edit` | editor recepta | `authGuard` |
| `/recipe/:id` | detalji recepta | - |
| `/profile/**` | moj profil | `authGuard` |
| `/users/:id/**` | tudji profil | `ownUserProfileGuard` |
| `/admin`, `/admin/:category`, `/admin/reports` | administracija | `adminGuard` |

Guardovi su u `core/auth/guards/` i u feature folderima (`signup-step-guard`, `own-profile-only-guard`). `adminGuard` gleda `isAdmin` iz JWT-a.

## Auth

`Auth` servis drzi tokene u signalima i localStorage. `authInterceptor` dodaje Bearer token i na 401 zove refresh pa ponavlja zahtev. Ako refresh ne uspe, radi logout.

## API sloj

Svaki feature ima svoj `*-api.ts` u `core/`. Na primer `RecipeApi`, `RecipeInteractionApi`, `PantryApi`, `ShoppingListApi`, `ReportApi`, `NotificationApi`, `UserApi`.

`LocationApi` zove spoljni `countriesnow.space` za drzave, regije i gradove.

## Notifikacije

`NotificationWebSocket` se konektuje na `/ws` sa JWT-om, slusa `/user/queue/notifications` i salje podatke kroz `updates$`. Navbar ih prikazuje.

## Mapa

`features/home/recipe-map` koristi Leaflet i markercluster. Podaci dolaze sa `GET /api/home/map`.

## Testovi

Postoje samo dva spec fajla, `not-found.spec.ts` i `pantry.spec.ts`. Runner je Vitest.
