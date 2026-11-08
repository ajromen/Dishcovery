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