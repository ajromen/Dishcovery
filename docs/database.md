# Baza

PostgreSQL 18, baza `dishcovery`. Hibernate pravi tabelu iz entiteta (`ddl-auto=update`), a SQL skripte se vrte pri startu.

## Skripte

- `report-schema.sql` - check constraint-i za `report`
- `shopping-schema.sql` - popravke za `shopping_list`
- `data.sql` - demo podaci i sifarnici
- `back/sql/*.sql` - pomocni upiti, ne vrte se automatski

Demo nalozi:

| Username | Lozinka | Rola |
| --- | --- | --- |
| `nikola` | `nikola123` | USER |
| `admin` | `admin123` | ADMIN |

## Tabele

Korisnici:

- `users` - korisnik, profil, lokacija, lajkovani i skoro gledani recepti
- `refresh_token` - hash refresh tokena
- `email_token` - tokeni za verifikaciju i reset lozinke

Recepti:

- `recipe` - recept, autor, lokacija, cover, remix polja
- `recipe_ingredient` - veza recept i sastojak, kolicina i jedinica
- `preparation_step` - koraci pripreme
- `recipe_rating` - ocena korisnika za recept
- `review_comment` - komentari i odgovori
- `image` - slike u bazi kao `byte[]`

Sifarnici:

- `ingredient` - sastojak, brend, kategorija, alergeni
- `allergen`, `diet`, `dish_type`, `meal_type`, `ingredient_category` - id i naziv
- `preparation_type` - ima `time_required`
- `measuring_unit` - tip i faktor konverzije

Lokacije:

- `country`, `region`, `city`, `location` - hijerarhija i koordinate

Pantry i kupovina:

- `ingredient_user` - pantry stavka (tabela se zove `ingredient_user` iako je entitet `Pantry`)
- `shopping_list` - lista kupovine
- `shopping_list_item` - stavka liste

Ostalo:

- `notification` - notifikacija, `target_path` i `event_key`
- `report` - prijava sadrzaja
- `addition_request` - zahtev za novu kategoriju

## Napomena

Za direktan pristup:

```bash
docker exec -it dishcovery-db psql -U postgres -d dishcovery
```

Testovi koriste H2, pa PostgreSQL specificni upiti nisu pokriveni testovima.
