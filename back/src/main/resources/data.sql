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
