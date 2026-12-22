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
          (CAST('00000000-0000-0000-0000-0000000000a6' AS uuid), 'french-toast.png')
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
                         )
) AS v(id, name, description, portions, prep_time, rating, rate_count,
       dish_type, image_id, created_at)
         JOIN dish_type dt ON dt.name = v.dish_type
WHERE u.username = 'admin'
    ON CONFLICT (id) DO NOTHING;

-- Demo regions and locations for the home map.
WITH demo_regions(country_name, region_name) AS (
    VALUES
        ('Italy', 'Lazio'),
        ('Italy', 'Emilia-Romagna'),
        ('Belgium', 'Brussels-Capital Region'),
        ('France', 'Ile-de-France')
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
        ('France', 'Ile-de-France', 48.8566, 2.3522)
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
          (CAST('00000000-0000-0000-0000-0000000000b6' AS uuid), 'France', 'Ile-de-France')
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
