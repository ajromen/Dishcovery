-- Demo accounts (passwords are stored as BCrypt hashes).
CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO users (id, username, email, email_verified, password, number_of_recipes, role)
VALUES
    ('11111111-1111-4111-8111-111111111111', 'nikola', 'nikola@dishcovery.local', TRUE,
     crypt('nikola123', gen_salt('bf', 10)), 0, 'USER'),
    ('22222222-2222-4222-8222-222222222222', 'admin', 'admin@dishcovery.local', TRUE,
     crypt('admin123', gen_salt('bf', 10)), 0, 'ADMIN')
ON CONFLICT (username) DO NOTHING;

INSERT INTO measuring_unit (name, abbreviation, unit_type, factor_to_base)
VALUES ('milligram', 'mg', 'MASS', 0.001),
       ('gram', 'g', 'MASS', 1),
       ('kilogram', 'kg', 'MASS', 1000),
       ('milliliter', 'ml', 'VOLUME', 1),
       ('centiliter', 'cl', 'VOLUME', 10),
       ('deciliter', 'dl', 'VOLUME', 100),
       ('liter', 'l', 'VOLUME', 1000),
       ('teaspoon', 'tsp', 'VOLUME', 5),
       ('tablespoon', 'tbsp', 'VOLUME', 15),
       ('piece', 'pc', 'COUNT', NULL),
       ('pinch', 'pinch', 'COUNT', NULL) ON CONFLICT (abbreviation) DO NOTHING;

-- ALLERGEN 5
INSERT INTO allergen (name)
SELECT v.name FROM (VALUES
                        ('Cereals containing gluten'), ('Crustaceans'), ('Eggs'), ('Fish'),
                        ('Peanuts'), ('Soybeans'), ('Milk'), ('Tree nuts'), ('Celery'),
                        ('Mustard'), ('Sesame'), ('Sulphur dioxide and sulphites'),
                        ('Lupin'), ('Molluscs')
                   ) AS v(name)
WHERE NOT EXISTS (SELECT 1 FROM allergen t WHERE t.name = v.name);

-- DIET
INSERT INTO diet (name)
SELECT v.name FROM (VALUES
                        ('Vegetarian'), ('Vegan'), ('Pescatarian'), ('Gluten-free'),
                        ('Lactose-free'), ('Dairy-free'), ('Keto'), ('Low-carb'), ('Paleo'),
                        ('Mediterranean'), ('Low-fat'), ('Halal')
                   ) AS v(name)
WHERE NOT EXISTS (SELECT 1 FROM diet t WHERE t.name = v.name);

-- DISH_TYPE
INSERT INTO dish_type (name)
SELECT v.name FROM (VALUES
                        ('Appetizer'), ('Soup'), ('Salad'), ('Main course'), ('Side dish'),
                        ('Dessert'), ('Snack'), ('Beverage'), ('Sauce'), ('Bread and pastry'),
                        ('Breakfast dish')
                   ) AS v(name)
WHERE NOT EXISTS (SELECT 1 FROM dish_type t WHERE t.name = v.name);

-- MEAL_TYPE
INSERT INTO meal_type (name)
SELECT v.name FROM (VALUES
                        ('Breakfast'), ('Brunch'), ('Lunch'), ('Dinner'), ('Snack')
                   ) AS v(name)
WHERE NOT EXISTS (SELECT 1 FROM meal_type t WHERE t.name = v.name);

INSERT INTO preparation_type (name, is_time_required)
SELECT v.name, v.is_time_required
FROM (VALUES
          ('Cooking', TRUE),
          ('Baking', TRUE),
          ('Frying', TRUE),
          ('Stewing', TRUE),
          ('Grilling', TRUE),
          ('Breading', TRUE),
          ('Steaming', TRUE),
          ('No thermal processing', FALSE),
          ('Other', FALSE)
     ) AS v(name, is_time_required)
WHERE NOT EXISTS (SELECT 1 FROM preparation_type t WHERE t.name = v.name);

-- INGREDIENT_CATEGORY
INSERT INTO ingredient_category (name)
SELECT v.name FROM (VALUES
                        ('Vegetables'), ('Fruits'), ('Meat'), ('Fish and seafood'),
                        ('Dairy'), ('Eggs'), ('Grains and cereals'), ('Pasta and noodles'),
                        ('Legumes'), ('Nuts and seeds'), ('Herbs'), ('Spices'),
                        ('Oils and fats'), ('Sweeteners'), ('Baking essentials'),
                        ('Condiments and sauces'), ('Bread and bakery'), ('Canned goods'),
                        ('Frozen foods'), ('Beverages')
                   ) AS v(name)
WHERE NOT EXISTS (SELECT 1 FROM ingredient_category t WHERE t.name = v.name);

-- COUNTRY
INSERT INTO country (name) VALUES
                               ('Afghanistan'), ('Albania'), ('Algeria'), ('Andorra'), ('Angola'),
                               ('Antigua and Barbuda'), ('Argentina'), ('Armenia'), ('Australia'), ('Austria'),
                               ('Azerbaijan'), ('Bahamas'), ('Bahrain'), ('Bangladesh'), ('Barbados'),
                               ('Belarus'), ('Belgium'), ('Belize'), ('Benin'), ('Bhutan'),
                               ('Bolivia'), ('Bosnia and Herzegovina'), ('Botswana'), ('Brazil'), ('Brunei'),
                               ('Bulgaria'), ('Burkina Faso'), ('Burundi'), ('Cabo Verde'), ('Cambodia'),
                               ('Cameroon'), ('Canada'), ('Central African Republic'), ('Chad'), ('Chile'),
                               ('China'), ('Colombia'), ('Comoros'), ('Congo'), ('Costa Rica'),
                               ('Croatia'), ('Cuba'), ('Cyprus'), ('Czechia'),
                               ('Democratic Republic of the Congo'), ('Denmark'), ('Djibouti'), ('Dominica'),
                               ('Dominican Republic'), ('Ecuador'), ('Egypt'), ('El Salvador'),
                               ('Equatorial Guinea'), ('Eritrea'), ('Estonia'), ('Eswatini'), ('Ethiopia'),
                               ('Fiji'), ('Finland'), ('France'), ('Gabon'), ('Gambia'),
                               ('Georgia'), ('Germany'), ('Ghana'), ('Greece'), ('Grenada'),
                               ('Guatemala'), ('Guinea'), ('Guinea-Bissau'), ('Guyana'), ('Haiti'),
                               ('Honduras'), ('Hungary'), ('Iceland'), ('India'), ('Indonesia'),
                               ('Iran'), ('Iraq'), ('Ireland'), ('Israel'), ('Italy'),
                               ('Ivory Coast'), ('Jamaica'), ('Japan'), ('Jordan'), ('Kazakhstan'),
                               ('Kenya'), ('Kiribati'), ('Kuwait'), ('Kyrgyzstan'), ('Laos'),
                               ('Latvia'), ('Lebanon'), ('Lesotho'), ('Liberia'), ('Libya'),
                               ('Liechtenstein'), ('Lithuania'), ('Luxembourg'), ('Madagascar'), ('Malawi'),
                               ('Malaysia'), ('Maldives'), ('Mali'), ('Malta'), ('Marshall Islands'),
                               ('Mauritania'), ('Mauritius'), ('Mexico'), ('Micronesia'), ('Moldova'),
                               ('Monaco'), ('Mongolia'), ('Montenegro'), ('Morocco'), ('Mozambique'),
                               ('Myanmar'), ('Namibia'), ('Nauru'), ('Nepal'), ('Netherlands'),
                               ('New Zealand'), ('Nicaragua'), ('Niger'), ('Nigeria'), ('North Korea'),
                               ('North Macedonia'), ('Norway'), ('Oman'), ('Pakistan'), ('Palau'),
                               ('Palestine'), ('Panama'), ('Papua New Guinea'), ('Paraguay'), ('Peru'),
                               ('Philippines'), ('Poland'), ('Portugal'), ('Qatar'), ('Romania'),
                               ('Russia'), ('Rwanda'), ('Saint Kitts and Nevis'), ('Saint Lucia'),
                               ('Saint Vincent and the Grenadines'), ('Samoa'), ('San Marino'),
                               ('Sao Tome and Principe'), ('Saudi Arabia'), ('Senegal'), ('Serbia'),
                               ('Seychelles'), ('Sierra Leone'), ('Singapore'), ('Slovakia'), ('Slovenia'),
                               ('Solomon Islands'), ('Somalia'), ('South Africa'), ('South Korea'),
                               ('South Sudan'), ('Spain'), ('Sri Lanka'), ('Sudan'), ('Suriname'),
                               ('Sweden'), ('Switzerland'), ('Syria'), ('Tajikistan'), ('Tanzania'),
                               ('Thailand'), ('Timor-Leste'), ('Togo'), ('Tonga'), ('Trinidad and Tobago'),
                               ('Tunisia'), ('Turkey'), ('Turkmenistan'), ('Tuvalu'), ('Uganda'),
                               ('Ukraine'), ('United Arab Emirates'), ('United Kingdom'), ('United States'),
                               ('Uruguay'), ('Uzbekistan'), ('Vanuatu'), ('Vatican City'), ('Venezuela'),
                               ('Vietnam'), ('Yemen'), ('Zambia'), ('Zimbabwe')
ON CONFLICT (name) DO NOTHING;



INSERT INTO image (id, file_name, content_type, size_bytes, data, uploaded_at)
SELECT v.id, v.file_name, 'image/png', length(p.png), p.png, now()
FROM (VALUES
          (CAST('00000000-0000-0000-0000-0000000000a3' AS uuid), 'margherita.png'),
          (CAST('00000000-0000-0000-0000-0000000000a4' AS uuid), 'lasagna.png'),
          (CAST('00000000-0000-0000-0000-0000000000a5' AS uuid), 'waffles.png'),
          (CAST('00000000-0000-0000-0000-0000000000a6' AS uuid), 'french-toast.png'),
          (CAST('00000000-0000-0000-0000-0000000000a7' AS uuid), 'carbonara.png'),
          (CAST('00000000-0000-0000-0000-0000000000a8' AS uuid), 'tiramisu.png'),
          (CAST('00000000-0000-0000-0000-0000000000a9' AS uuid), 'risotto.png'),
          (CAST('00000000-0000-0000-0000-0000000000aa' AS uuid), 'ragu.png'),
          (CAST('00000000-0000-0000-0000-0000000000ab' AS uuid), 'waffles-berries.png'),
          (CAST('00000000-0000-0000-0000-0000000000ac' AS uuid), 'mushroom-pasta.png'),
          (CAST('00000000-0000-0000-0000-0000000000ad' AS uuid), 'brussels-stew.png'),
          (CAST('00000000-0000-0000-0000-0000000000ae' AS uuid), 'stoemp.png'),
          (CAST('00000000-0000-0000-0000-0000000000af' AS uuid), 'mussels-fries.png'),
          (CAST('00000000-0000-0000-0000-0000000000b0' AS uuid), 'speculoos.png'),
          (CAST('00000000-0000-0000-0000-0000000000b1' AS uuid), 'croque-monsieur.png'),
          (CAST('00000000-0000-0000-0000-0000000000b2' AS uuid), 'ratatouille.png'),
          (CAST('00000000-0000-0000-0000-0000000000b7' AS uuid), 'crepes.png'),
          (CAST('00000000-0000-0000-0000-0000000000b8' AS uuid), 'onion-soup.png'),
          (CAST('00000000-0000-0000-0000-0000000000b9' AS uuid), 'quiche.png'),
          (CAST('00000000-0000-0000-0000-0000000000ba' AS uuid), 'tart-tatin.png'),
          (CAST('00000000-0000-0000-0000-0000000000bb' AS uuid), 'sushi-rolls.png'),
          (CAST('00000000-0000-0000-0000-0000000000bc' AS uuid), 'ramen.png'),
          (CAST('00000000-0000-0000-0000-0000000000bd' AS uuid), 'bagel.png'),
          (CAST('00000000-0000-0000-0000-0000000000be' AS uuid), 'cheesecake.png')
     ) AS v(id, file_name)
         CROSS JOIN (
    SELECT decode(
                   'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==',
                   'base64'
           ) AS png
) AS p
ON CONFLICT (id) DO NOTHING;
INSERT INTO recipe (
    id, name, description, portions, prep_time, rating, rate_count,
    favorite_count, author_id, dish_type_id, cover_image_id, created_at
)
SELECT
    v.id,
    v.name,
    v.description,
    v.portions,
    v.prep_time,
    v.rating,
    v.rate_count,
    0,
    u.id,
    dt.id,
    v.image_id,
    v.created_at
FROM users u
         CROSS JOIN (VALUES
                         (
                             CAST('00000000-0000-0000-0000-0000000000b3' AS uuid),
                             'Margherita Pizza',
                             'Classic Italian pizza with fresh mozzarella, tomato sauce and basil.',
                             2, 35, 4.8, 24,
                             'Main course',
                             CAST('00000000-0000-0000-0000-0000000000a3' AS uuid),
                             CAST('2026-10-12 18:30:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000b4' AS uuid),
                             'Homemade Lasagna',
                             'Traditional layered lasagna with rich tomato sauce, cheese and herbs.',
                             6, 60, 4.9, 31,
                             'Main course',
                             CAST('00000000-0000-0000-0000-0000000000a4' AS uuid),
                             CAST('2026-10-20 12:15:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000b5' AS uuid),
                             'Belgian Waffles',
                             'Golden and crispy Belgian waffles served with fresh berries.',
                             4, 25, 4.7, 15,
                             'Breakfast dish',
                             CAST('00000000-0000-0000-0000-0000000000a5' AS uuid),
                             CAST('2026-11-03 08:45:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000b6' AS uuid),
                             'French Toast',
                             'Soft brioche slices dipped in cinnamon and egg, then pan-fried.',
                             2, 15, 4.5, 12,
                             'Breakfast dish',
                             CAST('00000000-0000-0000-0000-0000000000a6' AS uuid),
                             CAST('2026-11-18 09:10:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000b7' AS uuid),
                             'Roman Cacio e Pepe',
                             'A simple Roman pasta with pecorino cheese and freshly cracked black pepper.',
                             2, 25, 4.8, 18, 'Main course',
                             CAST('00000000-0000-0000-0000-0000000000a7' AS uuid),
                             CAST('2026-11-20 18:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000b8' AS uuid),
                             'Bolognese Tagliatelle',
                             'Fresh tagliatelle served with a slow-cooked tomato and beef ragù.',
                             4, 90, 4.9, 22, 'Main course',
                             CAST('00000000-0000-0000-0000-0000000000a8' AS uuid),
                             CAST('2026-11-21 12:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000b9' AS uuid),
                             'Mushroom Risotto',
                             'Creamy rice cooked with mushrooms, stock and parmesan.',
                             3, 40, 4.6, 14, 'Main course',
                             CAST('00000000-0000-0000-0000-0000000000a9' AS uuid),
                             CAST('2026-11-22 12:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000ba' AS uuid),
                             'Belgian Waffles with Berries',
                             'Crisp waffles served with seasonal berries and a little powdered sugar.',
                             4, 30, 4.7, 17, 'Breakfast dish',
                             CAST('00000000-0000-0000-0000-0000000000aa' AS uuid),
                             CAST('2026-11-23 09:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000bb' AS uuid),
                             'Brussels-Style Beef Stew',
                             'Tender beef slowly simmered with onions, herbs and dark ale.',
                             4, 120, 4.8, 20, 'Main course',
                             CAST('00000000-0000-0000-0000-0000000000ab' AS uuid),
                             CAST('2026-11-24 18:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000bc' AS uuid),
                             'Belgian Stoemp',
                             'Mashed potatoes combined with carrots and served with herbs.',
                             4, 45, 4.5, 12, 'Side dish',
                             CAST('00000000-0000-0000-0000-0000000000ac' AS uuid),
                             CAST('2026-11-25 17:30:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000bd' AS uuid),
                             'Mussels and Fries',
                             'Steamed mussels with herbs, served with golden fries.',
                             2, 35, 4.7, 19, 'Main course',
                             CAST('00000000-0000-0000-0000-0000000000ad' AS uuid),
                             CAST('2026-11-26 19:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000be' AS uuid),
                             'Speculoos Biscuits',
                             'Spiced, crunchy biscuits with cinnamon and brown sugar.',
                             8, 35, 4.6, 16, 'Dessert',
                             CAST('00000000-0000-0000-0000-0000000000ae' AS uuid),
                             CAST('2026-11-27 15:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000bf' AS uuid),
                             'Parisian Croque Monsieur',
                             'Toasted bread filled with ham and cheese, topped with creamy sauce.',
                             2, 20, 4.5, 11, 'Main course',
                             CAST('00000000-0000-0000-0000-0000000000af' AS uuid),
                             CAST('2026-11-28 12:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000c0' AS uuid),
                             'French Onion Soup',
                             'Slow-cooked onions in a savory broth with toasted bread and melted cheese.',
                             4, 70, 4.8, 21, 'Soup',
                             CAST('00000000-0000-0000-0000-0000000000b0' AS uuid),
                             CAST('2026-11-29 13:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000c1' AS uuid),
                             'Classic Quiche Lorraine',
                             'Savory pastry filled with eggs, cream and smoky bacon.',
                             6, 55, 4.7, 15, 'Main course',
                             CAST('00000000-0000-0000-0000-0000000000b1' AS uuid),
                             CAST('2026-11-30 12:30:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000c2' AS uuid),
                             'Ratatouille',
                             'A colorful stew of eggplant, zucchini, peppers and tomatoes.',
                             4, 60, 4.6, 13, 'Main course',
                             CAST('00000000-0000-0000-0000-0000000000b2' AS uuid),
                             CAST('2026-12-01 18:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000c3' AS uuid),
                             'Tarte Tatin',
                             'Caramelized apples baked beneath a buttery pastry crust.',
                             6, 65, 4.9, 23, 'Dessert',
                             CAST('00000000-0000-0000-0000-0000000000b7' AS uuid),
                             CAST('2026-12-02 16:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000c4' AS uuid),
                             'Tokyo Salmon Sushi Rolls',
                             'Seasoned rice and fresh salmon wrapped in crisp nori.',
                             3, 45, 4.8, 19, 'Main course',
                             CAST('00000000-0000-0000-0000-0000000000b8' AS uuid),
                             CAST('2026-12-03 12:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000c5' AS uuid),
                             'Shoyu Ramen',
                             'A warming soy-based broth with noodles, egg and scallions.',
                             2, 60, 4.9, 25, 'Soup',
                             CAST('00000000-0000-0000-0000-0000000000b9' AS uuid),
                             CAST('2026-12-04 18:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000c6' AS uuid),
                             'Osaka Okonomiyaki',
                             'Savory cabbage pancake finished with a sweet and tangy sauce.',
                             2, 35, 4.7, 18, 'Main course',
                             CAST('00000000-0000-0000-0000-0000000000ba' AS uuid),
                             CAST('2026-12-05 19:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000c7' AS uuid),
                             'Vegetable Tempura',
                             'Lightly battered seasonal vegetables fried until crisp.',
                             4, 30, 4.5, 14, 'Appetizer',
                             CAST('00000000-0000-0000-0000-0000000000bb' AS uuid),
                             CAST('2026-12-06 17:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000c8' AS uuid),
                             'Matcha Pancakes',
                             'Fluffy pancakes with earthy matcha and a touch of honey.',
                             3, 25, 4.6, 16, 'Breakfast dish',
                             CAST('00000000-0000-0000-0000-0000000000bc' AS uuid),
                             CAST('2026-12-07 09:00:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000c9' AS uuid),
                             'New York Everything Bagel',
                             'A chewy bagel topped with sesame, poppy seeds and onion.',
                             4, 35, 4.7, 20, 'Breakfast dish',
                             CAST('00000000-0000-0000-0000-0000000000bd' AS uuid),
                             CAST('2026-12-08 08:30:00+00' AS timestamptz)
                         ),
                         (
                             CAST('00000000-0000-0000-0000-0000000000ca' AS uuid),
                             'New York Cheesecake',
                             'Rich baked cheesecake with a crumbly biscuit base.',
                             8, 90, 4.9, 27, 'Dessert',
                             CAST('00000000-0000-0000-0000-0000000000be' AS uuid),
                             CAST('2026-12-09 14:00:00+00' AS timestamptz)
                         )
) AS v(id, name, description, portions, prep_time, rating, rate_count,
       dish_type, image_id, created_at)
         JOIN dish_type dt ON dt.name = v.dish_type
WHERE u.username = 'admin'
    ON CONFLICT (id) DO NOTHING;

-- Demo regions and locations for the home map.
-- Recipe groups intentionally share locations to exercise clusters with 2, 3, 4, and 5 recipes.
WITH demo_regions(country_name, region_name) AS (
    VALUES
        ('Italy', 'Lazio'),
        ('Italy', 'Emilia-Romagna'),
        ('Belgium', 'Brussels-Capital Region'),
        ('France', 'Ile-de-France'),
        ('Japan', 'Kanto'),
        ('United States', 'New York')
)
INSERT INTO region (country_id, name)
SELECT c.id, demo.region_name
FROM demo_regions demo
         JOIN country c ON c.name = demo.country_name
WHERE NOT EXISTS (
    SELECT 1
    FROM region r
    WHERE r.country_id = c.id
      AND r.name = demo.region_name
);

WITH demo_locations(country_name, region_name, latitude, longitude) AS (
    VALUES
        ('Italy', 'Lazio', 41.9028, 12.4964),
        ('Italy', 'Emilia-Romagna', 44.4949, 11.3426),
        ('Belgium', 'Brussels-Capital Region', 50.8503, 4.3517),
        ('France', 'Ile-de-France', 48.8566, 2.3522),
        ('Japan', 'Kanto', 35.6762, 139.6503),
        ('United States', 'New York', 40.7128, -74.0060)
)
INSERT INTO location (country_id, region_id, latitude, longitude)
SELECT c.id, r.id, demo.latitude, demo.longitude
FROM demo_locations demo
         JOIN country c ON c.name = demo.country_name
         JOIN region r ON r.country_id = c.id AND r.name = demo.region_name
WHERE NOT EXISTS (
    SELECT 1
    FROM location l
    WHERE l.country_id = c.id
      AND l.region_id = r.id
      AND l.city_id IS NULL
);

UPDATE recipe recipe
SET location_id = location.id
FROM (VALUES
          (CAST('00000000-0000-0000-0000-0000000000b3' AS uuid), 'Italy', 'Lazio'),
          (CAST('00000000-0000-0000-0000-0000000000b4' AS uuid), 'Italy', 'Emilia-Romagna'),
          (CAST('00000000-0000-0000-0000-0000000000b5' AS uuid), 'Belgium', 'Brussels-Capital Region'),
          (CAST('00000000-0000-0000-0000-0000000000b6' AS uuid), 'France', 'Ile-de-France'),
          (CAST('00000000-0000-0000-0000-0000000000b7' AS uuid), 'Italy', 'Lazio'),
          (CAST('00000000-0000-0000-0000-0000000000b8' AS uuid), 'Italy', 'Emilia-Romagna'),
          (CAST('00000000-0000-0000-0000-0000000000b9' AS uuid), 'Italy', 'Emilia-Romagna'),
          (CAST('00000000-0000-0000-0000-0000000000ba' AS uuid), 'Belgium', 'Brussels-Capital Region'),
          (CAST('00000000-0000-0000-0000-0000000000bb' AS uuid), 'Belgium', 'Brussels-Capital Region'),
          (CAST('00000000-0000-0000-0000-0000000000bc' AS uuid), 'Belgium', 'Brussels-Capital Region'),
          (CAST('00000000-0000-0000-0000-0000000000bd' AS uuid), 'France', 'Ile-de-France'),
          (CAST('00000000-0000-0000-0000-0000000000be' AS uuid), 'France', 'Ile-de-France'),
          (CAST('00000000-0000-0000-0000-0000000000bf' AS uuid), 'France', 'Ile-de-France'),
          (CAST('00000000-0000-0000-0000-0000000000c0' AS uuid), 'France', 'Ile-de-France'),
          (CAST('00000000-0000-0000-0000-0000000000c1' AS uuid), 'Japan', 'Kanto'),
          (CAST('00000000-0000-0000-0000-0000000000c2' AS uuid), 'Japan', 'Kanto'),
          (CAST('00000000-0000-0000-0000-0000000000c3' AS uuid), 'Japan', 'Kanto'),
          (CAST('00000000-0000-0000-0000-0000000000c4' AS uuid), 'Japan', 'Kanto'),
          (CAST('00000000-0000-0000-0000-0000000000c5' AS uuid), 'Japan', 'Kanto'),
          (CAST('00000000-0000-0000-0000-0000000000c6' AS uuid), 'United States', 'New York'),
          (CAST('00000000-0000-0000-0000-0000000000c7' AS uuid), 'United States', 'New York'),
          (CAST('00000000-0000-0000-0000-0000000000c8' AS uuid), 'United States', 'New York'),
          (CAST('00000000-0000-0000-0000-0000000000c9' AS uuid), 'United States', 'New York'),
          (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 'United States', 'New York')
     ) AS demo(recipe_id, country_name, region_name)
         JOIN country c ON c.name = demo.country_name
         JOIN region rg ON rg.country_id = c.id AND rg.name = demo.region_name
         JOIN LATERAL (
    SELECT location.id
    FROM location location
    WHERE location.country_id = c.id
      AND location.region_id = rg.id
      AND location.city_id IS NULL
    ORDER BY location.id
    LIMIT 1
) location ON TRUE
WHERE recipe.id = demo.recipe_id
  AND recipe.location_id IS NULL;

-- Demo account locations for the author region view on the home map.
UPDATE users u
SET location_id = (
    SELECT l.id
    FROM location l
             JOIN country c ON c.id = l.country_id AND c.name = demo.country_name
             JOIN region rg ON rg.id = l.region_id AND rg.name = demo.region_name
    WHERE l.city_id IS NULL
    ORDER BY l.id
    LIMIT 1
)
FROM (VALUES
          ('nikola', 'Italy', 'Lazio'),
          ('admin', 'France', 'Ile-de-France')
     ) AS demo(username, country_name, region_name)
WHERE u.username = demo.username
  AND u.location_id IS NULL;


INSERT INTO recipe_meal_type (recipe_id, meal_type_id)
SELECT r.id, m.id
FROM recipe r
         JOIN meal_type m ON (
    (r.name = 'Margherita Pizza' AND m.name IN ('Lunch', 'Dinner'))
        OR
    (r.name = 'Homemade Lasagna' AND m.name IN ('Lunch', 'Dinner'))
        OR
    (r.name = 'Belgian Waffles' AND m.name IN ('Breakfast', 'Brunch'))
        OR
    (r.name = 'French Toast' AND m.name IN ('Breakfast', 'Brunch'))
    )
WHERE r.id IN (
               CAST('00000000-0000-0000-0000-0000000000b3' AS uuid),
               CAST('00000000-0000-0000-0000-0000000000b4' AS uuid),
               CAST('00000000-0000-0000-0000-0000000000b5' AS uuid),
               CAST('00000000-0000-0000-0000-0000000000b6' AS uuid)
    )
ON CONFLICT DO NOTHING;

INSERT INTO recipe_diet (recipe_id, diet_id)
SELECT r.id, d.id
FROM recipe r
         JOIN diet d ON d.name = 'Vegetarian'
WHERE r.id = CAST('00000000-0000-0000-0000-0000000000b2' AS uuid)
ON CONFLICT DO NOTHING;

UPDATE users
SET number_of_recipes = (SELECT COUNT(*) FROM recipe WHERE author_id = users.id)
WHERE username = 'admin';

-- Demo reports submitted by nikola.
INSERT INTO report (reason, report_type, reported_instant, review_status, author_id,
                    reported_recipe_id, target_id, target_label, context_recipe_id)
SELECT demo.reason, 'RECIPE', now() - demo.age, 'NEW', u.id,
       r.id, CAST(r.id AS varchar), r.name, r.id
FROM (VALUES
          (CAST('00000000-0000-0000-0000-0000000000b3' AS uuid),
           'The preparation steps are missing.', INTERVAL '3 hours'),
          (CAST('00000000-0000-0000-0000-0000000000b4' AS uuid),
           'The cover image does not match the recipe.', INTERVAL '1 day'),
          (CAST('00000000-0000-0000-0000-0000000000b7' AS uuid),
           'The description contains incorrect information.', INTERVAL '2 days')
     ) AS demo(recipe_id, reason, age)
         JOIN recipe r ON r.id = demo.recipe_id
         JOIN users u ON u.username = 'nikola'
WHERE NOT EXISTS (
    SELECT 1
    FROM report existing
    WHERE existing.author_id = u.id
      AND existing.target_id = CAST(r.id AS varchar)
      AND existing.reason = demo.reason
);

-- Demo category requests submitted by nikola.
INSERT INTO addition_request (proposed_name, explanation, request_type, requested_instant, review_status, author_id)
SELECT demo.name, demo.explanation, demo.request_type, now() - demo.age, 'NEW', u.id
FROM (VALUES
          ('Fermented foods', 'For ingredients such as kimchi, miso and sauerkraut.',
           'INGREDIENT_CATEGORY', INTERVAL '1 hour'),
          ('Street food', 'For quick dishes that are usually sold at street stalls.',
           'DISH_TYPE', INTERVAL '5 hours'),
          ('Raw vegan', 'For plant-based recipes without any cooking.',
           'DIET', INTERVAL '3 days')
     ) AS demo(name, explanation, request_type, age)
         JOIN users u ON u.username = 'nikola'
WHERE NOT EXISTS (
    SELECT 1
    FROM addition_request existing
    WHERE existing.author_id = u.id
      AND existing.request_type = demo.request_type
      AND existing.proposed_name = demo.name
);

-- Unread admin notifications for the demo reports and requests above.
-- The event key keeps them from being added again on every startup.
INSERT INTO notification (content, created_at, seen, user_id, target_path, event_key)
SELECT 'New report submitted (#' || rp.id || ').', rp.reported_instant, FALSE, a.id,
       '/admin/reports', 'demo-report:' || rp.target_id
FROM report rp
         JOIN users author ON author.id = rp.author_id AND author.username = 'nikola'
         JOIN users a ON a.username = 'admin'
WHERE (rp.target_id, rp.reason) IN (
    ('00000000-0000-0000-0000-0000000000b3', 'The preparation steps are missing.'),
    ('00000000-0000-0000-0000-0000000000b4', 'The cover image does not match the recipe.'),
    ('00000000-0000-0000-0000-0000000000b7', 'The description contains incorrect information.')
)
ON CONFLICT (event_key) DO NOTHING;

INSERT INTO notification (content, created_at, seen, user_id, target_path, event_key)
SELECT 'New addition request: ' || ar.proposed_name || '.', ar.requested_instant, FALSE, a.id,
       '/admin/addition-requests', 'demo-addition-request:' || ar.request_type || ':' || ar.proposed_name
FROM addition_request ar
         JOIN users author ON author.id = ar.author_id AND author.username = 'nikola'
         JOIN users a ON a.username = 'admin'
WHERE (ar.request_type, ar.proposed_name) IN (
    ('INGREDIENT_CATEGORY', 'Fermented foods'),
    ('DISH_TYPE', 'Street food'),
    ('DIET', 'Raw vegan')
)
ON CONFLICT (event_key) DO NOTHING;

-- Demo ingredients used by nikola's recipes and pantry.
INSERT INTO ingredient (name, category_id)
SELECT demo.name, c.id
FROM (VALUES
          ('Spaghetti', 'Pasta and noodles'), ('Canned tomatoes', 'Canned goods'),
          ('Garlic', 'Vegetables'), ('Tomato', 'Vegetables'), ('Onion', 'Vegetables'),
          ('Olive oil', 'Oils and fats'), ('Fresh basil', 'Herbs'), ('Parsley', 'Herbs'),
          ('Parmesan', 'Dairy'), ('Milk', 'Dairy'), ('Butter', 'Dairy'), ('Eggs', 'Eggs'),
          ('Salt', 'Spices'), ('Flour', 'Baking essentials'), ('Baking powder', 'Baking essentials'),
          ('Banana', 'Fruits'), ('Bread', 'Bread and bakery')
     ) AS demo(name, category_name)
         LEFT JOIN ingredient_category c ON c.name = demo.category_name
WHERE NOT EXISTS (
    SELECT 1 FROM ingredient i WHERE lower(i.name) = lower(demo.name) AND i.brand IS NULL
);

INSERT INTO ingredient_allergen (ingredient_id, allergen_id)
SELECT i.id, a.id
FROM (VALUES
          ('Spaghetti', 'Cereals containing gluten'), ('Flour', 'Cereals containing gluten'),
          ('Bread', 'Cereals containing gluten'), ('Parmesan', 'Milk'), ('Milk', 'Milk'),
          ('Butter', 'Milk'), ('Eggs', 'Eggs')
     ) AS demo(ingredient_name, allergen_name)
         JOIN ingredient i ON i.name = demo.ingredient_name AND i.brand IS NULL
         JOIN allergen a ON a.name = demo.allergen_name
WHERE NOT EXISTS (
    SELECT 1 FROM ingredient_allergen ia WHERE ia.ingredient_id = i.id AND ia.allergen_id = a.id
);

-- Demo recipes written by nikola.
INSERT INTO image (id, file_name, content_type, size_bytes, data, uploaded_at)
SELECT v.id, v.file_name, 'image/png', length(p.png), p.png, now()
FROM (VALUES
          (CAST('00000000-0000-0000-0000-0000000000f1' AS uuid), 'spaghetti-pomodoro.png'),
          (CAST('00000000-0000-0000-0000-0000000000f2' AS uuid), 'banana-pancakes.png'),
          (CAST('00000000-0000-0000-0000-0000000000f3' AS uuid), 'tomato-omelette.png'),
          (CAST('00000000-0000-0000-0000-0000000000f4' AS uuid), 'garlic-bread.png')
     ) AS v(id, file_name)
         CROSS JOIN (
    SELECT decode(
                   'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==',
                   'base64'
           ) AS png
) AS p
ON CONFLICT (id) DO NOTHING;

INSERT INTO recipe (
    id, name, description, portions, prep_time, rating, rate_count,
    favorite_count, author_id, dish_type_id, cover_image_id, location_id, created_at
)
SELECT v.id, v.name, v.description, v.portions, v.prep_time, 0, 0,
       0, u.id, dt.id, v.image_id,
       (SELECT min(l.id)
        FROM location l
                 JOIN country c ON c.id = l.country_id AND c.name = v.country_name
                 JOIN region rg ON rg.id = l.region_id AND rg.name = v.region_name
        WHERE l.city_id IS NULL),
       v.created_at
FROM (VALUES
          (CAST('00000000-0000-0000-0000-0000000000e1' AS uuid), 'Spaghetti al Pomodoro',
           'Spaghetti in a simple tomato, garlic and basil sauce.', 2, 25, 'Main course',
           CAST('00000000-0000-0000-0000-0000000000f1' AS uuid), 'Italy', 'Lazio',
           CAST('2026-12-20 17:30:00+00' AS timestamptz)),
          (CAST('00000000-0000-0000-0000-0000000000e2' AS uuid), 'Banana Pancakes',
           'Fluffy pancakes sweetened with ripe banana.', 3, 20, 'Breakfast dish',
           CAST('00000000-0000-0000-0000-0000000000f2' AS uuid), 'United States', 'New York',
           CAST('2026-12-22 08:15:00+00' AS timestamptz)),
          (CAST('00000000-0000-0000-0000-0000000000e3' AS uuid), 'Tomato Omelette',
           'A quick omelette with tomato and onion.', 1, 12, 'Breakfast dish',
           CAST('00000000-0000-0000-0000-0000000000f3' AS uuid), 'France', 'Ile-de-France',
           CAST('2026-12-24 07:45:00+00' AS timestamptz)),
          (CAST('00000000-0000-0000-0000-0000000000e4' AS uuid), 'Garlic Bread',
           'Crispy baked bread with garlic and parsley butter.', 4, 15, 'Snack',
           CAST('00000000-0000-0000-0000-0000000000f4' AS uuid), 'United States', 'New York',
           CAST('2026-12-26 16:00:00+00' AS timestamptz))
     ) AS v(id, name, description, portions, prep_time, dish_type, image_id,
            country_name, region_name, created_at)
         JOIN users u ON u.username = 'nikola'
         JOIN dish_type dt ON dt.name = v.dish_type
ON CONFLICT (id) DO NOTHING;

INSERT INTO recipe_meal_type (recipe_id, meal_type_id)
SELECT r.id, m.id
FROM (VALUES
          (CAST('00000000-0000-0000-0000-0000000000e1' AS uuid), 'Lunch'),
          (CAST('00000000-0000-0000-0000-0000000000e1' AS uuid), 'Dinner'),
          (CAST('00000000-0000-0000-0000-0000000000e2' AS uuid), 'Breakfast'),
          (CAST('00000000-0000-0000-0000-0000000000e2' AS uuid), 'Brunch'),
          (CAST('00000000-0000-0000-0000-0000000000e3' AS uuid), 'Breakfast'),
          (CAST('00000000-0000-0000-0000-0000000000e4' AS uuid), 'Snack')
     ) AS demo(recipe_id, meal_name)
         JOIN recipe r ON r.id = demo.recipe_id
         JOIN meal_type m ON m.name = demo.meal_name
ON CONFLICT DO NOTHING;

INSERT INTO recipe_diet (recipe_id, diet_id)
SELECT r.id, d.id
FROM recipe r
         JOIN diet d ON d.name = 'Vegetarian'
WHERE r.id IN (
               CAST('00000000-0000-0000-0000-0000000000e2' AS uuid),
               CAST('00000000-0000-0000-0000-0000000000e3' AS uuid),
               CAST('00000000-0000-0000-0000-0000000000e4' AS uuid)
    )
ON CONFLICT DO NOTHING;

-- Ingredients and steps are added only while a recipe has none, so later edits are kept.
INSERT INTO ingredient_recipe (recipe_id, ingredient_id, quantity, measuring_unit_id)
SELECT r.id, i.id, demo.quantity, mu.id
FROM (VALUES
          (CAST('00000000-0000-0000-0000-0000000000e1' AS uuid), 'Spaghetti', 200, 'g'),
          (CAST('00000000-0000-0000-0000-0000000000e1' AS uuid), 'Canned tomatoes', 400, 'g'),
          (CAST('00000000-0000-0000-0000-0000000000e1' AS uuid), 'Garlic', 2, 'pc'),
          (CAST('00000000-0000-0000-0000-0000000000e1' AS uuid), 'Olive oil', 2, 'tbsp'),
          (CAST('00000000-0000-0000-0000-0000000000e1' AS uuid), 'Fresh basil', 10, 'g'),
          (CAST('00000000-0000-0000-0000-0000000000e1' AS uuid), 'Parmesan', 30, 'g'),
          (CAST('00000000-0000-0000-0000-0000000000e2' AS uuid), 'Banana', 2, 'pc'),
          (CAST('00000000-0000-0000-0000-0000000000e2' AS uuid), 'Flour', 180, 'g'),
          (CAST('00000000-0000-0000-0000-0000000000e2' AS uuid), 'Milk', 200, 'ml'),
          (CAST('00000000-0000-0000-0000-0000000000e2' AS uuid), 'Eggs', 1, 'pc'),
          (CAST('00000000-0000-0000-0000-0000000000e2' AS uuid), 'Baking powder', 2, 'tsp'),
          (CAST('00000000-0000-0000-0000-0000000000e2' AS uuid), 'Butter', 20, 'g'),
          (CAST('00000000-0000-0000-0000-0000000000e3' AS uuid), 'Eggs', 3, 'pc'),
          (CAST('00000000-0000-0000-0000-0000000000e3' AS uuid), 'Tomato', 1, 'pc'),
          (CAST('00000000-0000-0000-0000-0000000000e3' AS uuid), 'Onion', 1, 'pc'),
          (CAST('00000000-0000-0000-0000-0000000000e3' AS uuid), 'Butter', 10, 'g'),
          (CAST('00000000-0000-0000-0000-0000000000e3' AS uuid), 'Salt', 1, 'pinch'),
          (CAST('00000000-0000-0000-0000-0000000000e4' AS uuid), 'Bread', 1, 'pc'),
          (CAST('00000000-0000-0000-0000-0000000000e4' AS uuid), 'Butter', 80, 'g'),
          (CAST('00000000-0000-0000-0000-0000000000e4' AS uuid), 'Garlic', 3, 'pc'),
          (CAST('00000000-0000-0000-0000-0000000000e4' AS uuid), 'Parsley', 10, 'g')
     ) AS demo(recipe_id, ingredient_name, quantity, unit)
         JOIN recipe r ON r.id = demo.recipe_id
         JOIN ingredient i ON i.name = demo.ingredient_name AND i.brand IS NULL
         JOIN measuring_unit mu ON mu.abbreviation = demo.unit
WHERE NOT EXISTS (SELECT 1 FROM ingredient_recipe existing WHERE existing.recipe_id = r.id);

INSERT INTO preparation_step (recipe_id, step_number, title, description, duration, preparation_type_id)
SELECT r.id, demo.step_number, demo.title, demo.description, demo.duration, pt.id
FROM (VALUES
          (CAST('00000000-0000-0000-0000-0000000000e1' AS uuid), 1, 'Make the sauce',
           'Gently cook the garlic in olive oil, add the tomatoes and simmer.', 15, 'Cooking'),
          (CAST('00000000-0000-0000-0000-0000000000e1' AS uuid), 2, 'Cook the spaghetti',
           'Boil in salted water until al dente, then drain.', 9, 'Cooking'),
          (CAST('00000000-0000-0000-0000-0000000000e1' AS uuid), 3, 'Combine and serve',
           'Toss the pasta in the sauce and top with basil and Parmesan.', 1, 'Other'),
          (CAST('00000000-0000-0000-0000-0000000000e2' AS uuid), 1, 'Mix the batter',
           'Mash the bananas, then whisk in the egg, milk, flour and baking powder.', 8, 'Other'),
          (CAST('00000000-0000-0000-0000-0000000000e2' AS uuid), 2, 'Fry the pancakes',
           'Melt the butter and fry small pancakes until golden on both sides.', 12, 'Frying'),
          (CAST('00000000-0000-0000-0000-0000000000e3' AS uuid), 1, 'Soften the vegetables',
           'Chop the onion and tomato and cook them in butter.', 7, 'Frying'),
          (CAST('00000000-0000-0000-0000-0000000000e3' AS uuid), 2, 'Cook the omelette',
           'Pour in the beaten, salted eggs and cook until just set.', 5, 'Frying'),
          (CAST('00000000-0000-0000-0000-0000000000e4' AS uuid), 1, 'Prepare the garlic butter',
           'Mix soft butter with crushed garlic and chopped parsley.', 5, 'Other'),
          (CAST('00000000-0000-0000-0000-0000000000e4' AS uuid), 2, 'Bake the bread',
           'Slice the bread, spread with the butter and bake at 200 C until crisp.', 10, 'Baking')
     ) AS demo(recipe_id, step_number, title, description, duration, preparation_type)
         JOIN recipe r ON r.id = demo.recipe_id
         JOIN preparation_type pt ON pt.name = demo.preparation_type
WHERE NOT EXISTS (SELECT 1 FROM preparation_step existing WHERE existing.recipe_id = r.id);

-- Demo pantry for nikola, added only while the pantry is empty.
-- Bananas and bread are left out so that some recipes have missing ingredients.
INSERT INTO ingredient_user (user_id, ingredient_id, quantity, measuring_unit_id, expiry_date)
SELECT u.id, i.id, demo.quantity, mu.id, CURRENT_DATE + demo.expires_in_days
FROM (VALUES
          ('Spaghetti', 500, 'g', 365), ('Canned tomatoes', 800, 'g', 300), ('Garlic', 5, 'pc', 20),
          ('Olive oil', 500, 'ml', 200), ('Fresh basil', 20, 'g', 3), ('Parmesan', 150, 'g', 30),
          ('Eggs', 10, 'pc', 14), ('Tomato', 4, 'pc', 5), ('Onion', 3, 'pc', 25),
          ('Butter', 200, 'g', 40), ('Milk', 1, 'l', 1), ('Flour', 1, 'kg', 180),
          ('Salt', 500, 'g', CAST(NULL AS integer))
     ) AS demo(ingredient_name, quantity, unit, expires_in_days)
         JOIN users u ON u.username = 'nikola'
         JOIN ingredient i ON i.name = demo.ingredient_name AND i.brand IS NULL
         JOIN measuring_unit mu ON mu.abbreviation = demo.unit
WHERE NOT EXISTS (SELECT 1 FROM ingredient_user existing WHERE existing.user_id = u.id);

UPDATE users
SET number_of_recipes = (SELECT COUNT(*) FROM recipe WHERE author_id = users.id)
WHERE username = 'nikola';

-- Demo expired pantry items and past shopping lists for nikola, each with its delivered notification.
-- The notification event key keeps them from being added again on every startup.
INSERT INTO ingredient (name, category_id)
SELECT demo.name, c.id
FROM (VALUES ('Yogurt', 'Dairy'), ('Ham', 'Meat')) AS demo(name, category_name)
         LEFT JOIN ingredient_category c ON c.name = demo.category_name
WHERE NOT EXISTS (
    SELECT 1 FROM ingredient i WHERE lower(i.name) = lower(demo.name) AND i.brand IS NULL
);

INSERT INTO ingredient_allergen (ingredient_id, allergen_id)
SELECT i.id, a.id
FROM ingredient i
         JOIN allergen a ON a.name = 'Milk'
WHERE i.name = 'Yogurt' AND i.brand IS NULL
  AND NOT EXISTS (
    SELECT 1 FROM ingredient_allergen ia WHERE ia.ingredient_id = i.id AND ia.allergen_id = a.id
);

WITH demo(ingredient_name, quantity, unit, days_ago, seen) AS (
    VALUES ('Yogurt', 500, 'g', 2, FALSE),
           ('Ham', 200, 'g', 5, TRUE)
), expired AS (
    INSERT INTO ingredient_user (user_id, ingredient_id, quantity, measuring_unit_id, expiry_date)
        SELECT u.id, i.id, demo.quantity, mu.id,
               CAST(now() AT TIME ZONE 'Europe/Belgrade' AS date) - demo.days_ago
        FROM demo
                 JOIN users u ON u.username = 'nikola'
                 JOIN ingredient i ON i.name = demo.ingredient_name AND i.brand IS NULL
                 JOIN measuring_unit mu ON mu.abbreviation = demo.unit
        WHERE NOT EXISTS (
            SELECT 1 FROM notification n WHERE n.event_key = 'demo-pantry-expiry:' || demo.ingredient_name
        )
        RETURNING user_id, ingredient_id, expiry_date
)
INSERT INTO notification (content, created_at, seen, user_id, target_path, event_key)
SELECT i.name || ' expires today.', CAST(e.expiry_date AS timestamp) AT TIME ZONE 'Europe/Belgrade',
       demo.seen, e.user_id, '/profile/pantry', 'demo-pantry-expiry:' || i.name
FROM expired e
         JOIN ingredient i ON i.id = e.ingredient_id
         JOIN demo ON demo.ingredient_name = i.name;

-- "Weekly groceries" is finished and archived, "Weekend breakfast" still has items to buy.
WITH demo(list_name, days_ago, shopping_time, archived, seen) AS (
    VALUES ('Weekly groceries', 9, CAST('10:00' AS time), TRUE, TRUE),
           ('Weekend breakfast', 1, CAST('17:30' AS time), FALSE, FALSE)
), demo_items(list_name, ingredient_name, quantity, unit, bought) AS (
    VALUES ('Weekly groceries', 'Eggs', 10, 'pc', TRUE),
           ('Weekly groceries', 'Butter', 200, 'g', TRUE),
           ('Weekly groceries', 'Yogurt', 500, 'g', TRUE),
           ('Weekly groceries', 'Ham', 200, 'g', TRUE),
           ('Weekend breakfast', 'Milk', 1, 'l', TRUE),
           ('Weekend breakfast', 'Banana', 4, 'pc', FALSE),
           ('Weekend breakfast', 'Baking powder', 20, 'g', FALSE)
), lists AS (
    INSERT INTO shopping_list (name, user_id, creation_time, shopping_date, shopping_time,
                               archived, permanently_active, reminder_sent)
        SELECT demo.list_name, u.id, now() - (demo.days_ago + 1) * INTERVAL '1 day',
               CAST(now() AT TIME ZONE 'Europe/Belgrade' AS date) - demo.days_ago,
               demo.shopping_time, demo.archived, FALSE, TRUE
        FROM demo
                 JOIN users u ON u.username = 'nikola'
        WHERE NOT EXISTS (
            SELECT 1 FROM notification n WHERE n.event_key = 'demo-shopping-reminder:' || demo.list_name
        )
        RETURNING id, name, user_id, shopping_date, shopping_time
), items AS (
    INSERT INTO shopping_list_item (shopping_list_id, ingredient_id, quantity, measuring_unit_id, bought)
        SELECT lists.id, i.id, di.quantity, mu.id, di.bought
        FROM lists
                 JOIN demo_items di ON di.list_name = lists.name
                 JOIN ingredient i ON i.name = di.ingredient_name AND i.brand IS NULL
                 JOIN measuring_unit mu ON mu.abbreviation = di.unit
)
INSERT INTO notification (content, created_at, seen, user_id, target_path, event_key)
SELECT 'Shopping reminder: ' || lists.name || ' is planned for '
           || to_char(lists.shopping_date + lists.shopping_time, 'DD.MM.YYYY "at" HH24:MI') || '.',
       (lists.shopping_date + lists.shopping_time) AT TIME ZONE 'Europe/Belgrade',
       demo.seen, lists.user_id, '/profile/shopping-lists/' || lists.id,
       'demo-shopping-reminder:' || lists.name
FROM lists
         JOIN demo ON demo.list_name = lists.name;

-- Demo ingredients for the New York Cheesecake recipe.
WITH demo_ingredients(name, category_name) AS (
    VALUES
        ('Cream cheese', 'Dairy'),
        ('Graham crackers', 'Bread and bakery'),
        ('Sugar', 'Sweeteners'),
        ('Eggs', 'Eggs'),
        ('Sour cream', 'Dairy'),
        ('Butter', 'Dairy'),
        ('Vanilla extract', 'Baking essentials'),
        ('All-purpose flour', 'Grains and cereals'),
        ('Salt', 'Spices')
)
INSERT INTO ingredient (name, category_id)
SELECT demo.name, category.id
FROM demo_ingredients demo
         JOIN ingredient_category category ON category.name = demo.category_name
WHERE NOT EXISTS (
    SELECT 1 FROM ingredient i WHERE i.name = demo.name AND i.brand IS NULL
);

INSERT INTO recipe_meal_type (recipe_id, meal_type_id)
SELECT r.id, m.id
FROM recipe r
         JOIN meal_type m ON m.name = 'Snack'
WHERE r.id = CAST('00000000-0000-0000-0000-0000000000ca' AS uuid)
ON CONFLICT DO NOTHING;

INSERT INTO recipe_diet (recipe_id, diet_id)
SELECT r.id, d.id
FROM recipe r
         JOIN diet d ON d.name = 'Vegetarian'
WHERE r.id = CAST('00000000-0000-0000-0000-0000000000ca' AS uuid)
ON CONFLICT DO NOTHING;

INSERT INTO ingredient_recipe (recipe_id, ingredient_id, quantity, measuring_unit_id)
SELECT v.recipe_id, i.id, v.quantity, mu.id
FROM (VALUES
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 'Cream cheese', 700.0, 'gram'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 'Graham crackers', 200.0, 'gram'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 'Sugar', 200.0, 'gram'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 'Eggs', 4.0, 'piece'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 'Sour cream', 200.0, 'gram'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 'Butter', 80.0, 'gram'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 'Vanilla extract', 2.0, 'teaspoon'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 'All-purpose flour', 2.0, 'tablespoon'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 'Salt', 1.0, 'pinch')
) AS v(recipe_id, ingredient_name, quantity, unit_abbreviation)
         JOIN ingredient i ON i.name = v.ingredient_name AND i.brand IS NULL
         JOIN measuring_unit mu ON mu.abbreviation = v.unit_abbreviation
WHERE NOT EXISTS (
    SELECT 1 FROM ingredient_recipe ir
    WHERE ir.recipe_id = v.recipe_id AND ir.ingredient_id = i.id
);

INSERT INTO preparation_step (recipe_id, step_number, title, description, duration, preparation_type_id)
SELECT v.recipe_id, v.step_number, v.title, v.description, v.duration, pt.id
FROM (VALUES
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 1, 'Make the crust',
     'Crush the graham crackers, mix with melted butter and press into the bottom of a springform pan.', 5, 'Other'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 2, 'Chill the crust',
     'Refrigerate the crust for 15 minutes while preparing the filling.', 15, 'No thermal processing'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 3, 'Beat the cream cheese',
     'Beat cream cheese and sugar until smooth, then add eggs one at a time.', 5, 'No thermal processing'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 4, 'Add remaining ingredients',
     'Mix in sour cream, vanilla extract, flour and salt until just combined.', 2, 'Other'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 5, 'Bake the cheesecake',
     'Pour the filling over the crust and bake at 160 C for about 50 minutes until the center is almost set.', 50, 'Baking'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 6, 'Cool and rest',
     'Turn off the oven and let the cheesecake cool inside for 1 hour, then refrigerate for at least 4 hours.', 60, 'Other'),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 7, 'Serve',
     'Slice and serve chilled.', NULL, 'No thermal processing')
) AS v(recipe_id, step_number, title, description, duration, preparation_type_name)
         JOIN preparation_type pt ON pt.name = v.preparation_type_name
ON CONFLICT (recipe_id, step_number) DO NOTHING;

-- Step photos for the New York Cheesecake recipe.
INSERT INTO image (id, file_name, content_type, size_bytes, data, uploaded_at)
SELECT v.id, v.file_name, 'image/png', length(p.png), p.png, now()
FROM (VALUES
    (CAST('00000000-0000-0000-0000-0000000000d1' AS uuid), 'cheesecake-step-1.png'),
    (CAST('00000000-0000-0000-0000-0000000000d2' AS uuid), 'cheesecake-step-2.png'),
    (CAST('00000000-0000-0000-0000-0000000000d3' AS uuid), 'cheesecake-step-3.png'),
    (CAST('00000000-0000-0000-0000-0000000000d4' AS uuid), 'cheesecake-step-4.png'),
    (CAST('00000000-0000-0000-0000-0000000000d5' AS uuid), 'cheesecake-step-5.png'),
    (CAST('00000000-0000-0000-0000-0000000000d6' AS uuid), 'cheesecake-step-6.png'),
    (CAST('00000000-0000-0000-0000-0000000000d7' AS uuid), 'cheesecake-step-7.png')
) AS v(id, file_name)
CROSS JOIN (
    SELECT decode(
        'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==',
        'base64'
    ) AS png
) AS p
ON CONFLICT (id) DO NOTHING;

INSERT INTO preparation_step_image (preparation_step_id, image_id)
SELECT ps.id, v.image_id
FROM (VALUES
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 1, CAST('00000000-0000-0000-0000-0000000000d1' AS uuid)),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 2, CAST('00000000-0000-0000-0000-0000000000d2' AS uuid)),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 3, CAST('00000000-0000-0000-0000-0000000000d3' AS uuid)),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 4, CAST('00000000-0000-0000-0000-0000000000d4' AS uuid)),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 5, CAST('00000000-0000-0000-0000-0000000000d5' AS uuid)),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 6, CAST('00000000-0000-0000-0000-0000000000d6' AS uuid)),
    (CAST('00000000-0000-0000-0000-0000000000ca' AS uuid), 7, CAST('00000000-0000-0000-0000-0000000000d7' AS uuid))
) AS v(recipe_id, step_number, image_id)
         JOIN recipe r ON r.id = v.recipe_id
         JOIN preparation_step ps ON ps.recipe_id = r.id AND ps.step_number = v.step_number
WHERE NOT EXISTS (
    SELECT 1 FROM preparation_step_image psi
    WHERE psi.preparation_step_id = ps.id AND psi.image_id = v.image_id
);
