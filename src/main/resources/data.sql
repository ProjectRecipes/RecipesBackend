-- Lookup tables
INSERT INTO meal_types (name) VALUES
                                  ('breakfast'), ('lunch'), ('dinner'), ('main course'),
                                  ('appetizer'), ('salad'), ('dessert'), ('drink');

INSERT INTO dish_types (name) VALUES
                                  ('soup'), ('stew'), ('pasta'), ('pizza'), ('sandwich'), ('burger'),
                                  ('risotto'), ('meat dish'), ('fish dish'), ('vegetable dish'),
                                  ('bakery product'), ('cake'), ('torte'), ('pancakes');

INSERT INTO diet_types (name) VALUES
                                  ('vegetarian'), ('vegan'), ('lenten'), ('non-lenten'), ('chrono'), ('pescatarian');

INSERT INTO ingredient_categories (name) VALUES
                                             ('vegetables'), ('fruit'), ('meat'), ('fish'), ('dairy'),
                                             ('grains'), ('spices'), ('nuts');

INSERT INTO allergens (name) VALUES
                                 ('gluten'), ('milk'), ('eggs'), ('peanuts'), ('tree nuts'),
                                 ('soy'), ('fish'), ('crustaceans'), ('sesame'), ('celery'), ('mustard');

-- ingredients
INSERT INTO ingredients (name, category_id, unit, type) VALUES
                                                            ('flour', (SELECT id FROM ingredient_categories WHERE name = 'grains'), 'GRAM', 'GENERIC'),
                                                            ('milk', (SELECT id FROM ingredient_categories WHERE name = 'dairy'),'MILLILITER', 'GENERIC'),
                                                            ('egg', (SELECT id FROM ingredient_categories WHERE name = 'dairy'), 'PIECE', 'GENERIC'),
                                                            ('peanuts',(SELECT id FROM ingredient_categories WHERE name = 'nuts'), 'GRAM', 'GENERIC'),
                                                            ('salt', (SELECT id FROM ingredient_categories WHERE name = 'spices'), 'GRAM', 'GENERIC'),
                                                            ('tomato', (SELECT id FROM ingredient_categories WHERE name = 'vegetables'), 'PIECE', 'GENERIC'),
                                                            ('chicken', (SELECT id FROM ingredient_categories WHERE name = 'meat'), 'GRAM', 'GENERIC');

-- branded ingredient
INSERT INTO ingredients (name, category_id, unit, type, brand, text_color) VALUES
    ('yogurt', (SELECT id FROM ingredient_categories WHERE name = 'dairy'), 'MILLILITER', 'BRANDED', 'Imlek', '#1E88E5');

-- ingredient and allergen links
INSERT INTO ingredient_allergens (ingredient_id, allergen_id) VALUES
                                                                  ((SELECT id FROM ingredients WHERE name = 'flour'), (SELECT id FROM allergens WHERE name = 'gluten')),
                                                                  ((SELECT id FROM ingredients WHERE name = 'milk'), (SELECT id FROM allergens WHERE name = 'milk')),
                                                                  ((SELECT id FROM ingredients WHERE name = 'egg'), (SELECT id FROM allergens WHERE name = 'eggs')),
                                                                  ((SELECT id FROM ingredients WHERE name = 'peanuts'), (SELECT id FROM allergens WHERE name = 'peanuts')),
                                                                  ((SELECT id FROM ingredients WHERE name = 'yogurt'), (SELECT id FROM allergens WHERE name = 'milk'));

-- Test users (password for both: 123)
INSERT INTO users (username, email, password, role, enabled, created_at) VALUES
                                                                             ('admin', 'admin@recipes.com', '$2a$04$Vbug2lwwJGrvUXTj6z7ff.97IzVBkrJ1XfApfGNl.Z695zqcnPYra', 'ADMIN', true, now()),
                                                                             ('user',  'user@recipes.com',  '$2a$04$Vbug2lwwJGrvUXTj6z7ff.97IzVBkrJ1XfApfGNl.Z695zqcnPYra', 'USER',  true, now());

INSERT INTO regions (name, country, latitude, longitude) VALUES
                                                             ('Vojvodina, Serbia', 'Serbia', 45.40, 19.90),
                                                             ('Belgrade, Serbia', 'Serbia', 44.79, 20.45),
                                                             ('Sumadija, Serbia', 'Serbia', 44.02, 20.91),
                                                             ('Macva, Serbia', 'Serbia', 44.75, 19.69),
                                                             ('Zlatibor, Serbia', 'Serbia', 43.73, 19.70),
                                                             ('Eastern Serbia, Serbia', 'Serbia', 43.90, 22.27),
                                                             ('Southern Serbia, Serbia', 'Serbia', 43.32, 21.90),
                                                             ('Bosnia and Herzegovina', 'Bosnia and Herzegovina', 43.92, 17.68),
                                                             ('Montenegro', 'Montenegro', 42.71, 19.37),
                                                             ('Dalmatia, Croatia', 'Croatia', 43.51, 16.44),
                                                             ('Slavonia, Croatia', 'Croatia', 45.55, 18.69),
                                                             ('North Macedonia', 'North Macedonia', 41.61, 21.75),
                                                             ('Hungary', 'Hungary', 47.16, 19.50),
                                                             ('Greece', 'Greece', 39.07, 21.82),
                                                             ('Italy', 'Italy', 41.87, 12.57);
-- ============================================================
-- US-7 (home page) test data: users, recipes, ratings, user ingredients
-- Password for all users below: 123
-- ============================================================

INSERT INTO users (username, email, password, role, enabled, created_at) VALUES
                                                                             ('marko',  'marko@recipes.com',  '$2a$04$Vbug2lwwJGrvUXTj6z7ff.97IzVBkrJ1XfApfGNl.Z695zqcnPYra', 'USER', true, now()),
                                                                             ('jelena', 'jelena@recipes.com', '$2a$04$Vbug2lwwJGrvUXTj6z7ff.97IzVBkrJ1XfApfGNl.Z695zqcnPYra', 'USER', true, now()),
                                                                             ('ana',    'ana@recipes.com',    '$2a$04$Vbug2lwwJGrvUXTj6z7ff.97IzVBkrJ1XfApfGNl.Z695zqcnPYra', 'USER', true, now()),
                                                                             ('petar',  'petar@recipes.com',  '$2a$04$Vbug2lwwJGrvUXTj6z7ff.97IzVBkrJ1XfApfGNl.Z695zqcnPYra', 'USER', true, now());

INSERT INTO ingredients (name, category_id, unit, type) VALUES
                                                            ('bread',       (SELECT id FROM ingredient_categories WHERE name = 'grains'),     'PIECE', 'GENERIC'),
                                                            ('ham',         (SELECT id FROM ingredient_categories WHERE name = 'meat'),       'GRAM',  'GENERIC'),
                                                            ('cheese',      (SELECT id FROM ingredient_categories WHERE name = 'dairy'),      'GRAM',  'GENERIC'),
                                                            ('butter',      (SELECT id FROM ingredient_categories WHERE name = 'dairy'),      'GRAM',  'GENERIC'),
                                                            ('carrot',      (SELECT id FROM ingredient_categories WHERE name = 'vegetables'), 'PIECE', 'GENERIC'),
                                                            ('onion',       (SELECT id FROM ingredient_categories WHERE name = 'vegetables'), 'PIECE', 'GENERIC'),
                                                            ('spaghetti',   (SELECT id FROM ingredient_categories WHERE name = 'grains'),     'GRAM',  'GENERIC'),
                                                            ('minced meat', (SELECT id FROM ingredient_categories WHERE name = 'meat'),       'GRAM',  'GENERIC'),
                                                            ('cocoa',       (SELECT id FROM ingredient_categories WHERE name = 'spices'),     'GRAM',  'GENERIC'),
                                                            ('sugar',       (SELECT id FROM ingredient_categories WHERE name = 'spices'),     'GRAM',  'GENERIC');

INSERT INTO ingredient_allergens (ingredient_id, allergen_id)
SELECT i.id, a.id
FROM (VALUES ('bread', 'gluten'), ('cheese', 'milk'), ('butter', 'milk'), ('spaghetti', 'gluten'))
         AS v(ingredient, allergen)
         JOIN ingredients i ON i.name = v.ingredient
         JOIN allergens a ON a.name = v.allergen;

-- days_ago: how many days before today the recipe was created
INSERT INTO recipes (title, author_id, meal_type_id, dish_type_id, servings, prep_time_minutes, created_at, updated_at)
SELECT v.title, u.id, m.id, d.id, v.servings, v.minutes, now() - make_interval(days => v.days_ago), now() - make_interval(days => v.days_ago)
FROM (VALUES
          ('Pancakes',                'marko',  'breakfast',   'pancakes', 4, 20, 65),
          ('Chicken soup',            'jelena', 'lunch',       'soup',     4, 60, 30),
          ('Ham and cheese sandwich', 'ana',    'breakfast',   'sandwich', 1,  5,  7),
          ('Spaghetti Bolognese',     'marko',  'main course', 'pasta',    4, 45, 50),
          ('Chocolate cake',          'jelena', 'dessert',     'cake',     8, 90,  0))
         AS v(title, author, meal_type, dish_type, servings, minutes, days_ago)
         JOIN users u ON u.username = v.author
         JOIN meal_types m ON m.name = v.meal_type
         JOIN dish_types d ON d.name = v.dish_type;

INSERT INTO recipe_diet_types (recipe_id, diet_type_id)
SELECT r.id, d.id
FROM (VALUES
          ('Pancakes', 'vegetarian'),
          ('Chicken soup', 'non-lenten'),
          ('Ham and cheese sandwich', 'non-lenten'),
          ('Spaghetti Bolognese', 'non-lenten'),
          ('Chocolate cake', 'vegetarian'))
         AS v(recipe, diet)
         JOIN recipes r ON r.title = v.recipe
         JOIN diet_types d ON d.name = v.diet;

INSERT INTO recipe_ingredients (recipe_id, ingredient_id)
SELECT r.id, i.id
FROM (VALUES
          ('Pancakes', 'flour'), ('Pancakes', 'milk'), ('Pancakes', 'egg'), ('Pancakes', 'salt'),
          ('Chicken soup', 'chicken'), ('Chicken soup', 'carrot'), ('Chicken soup', 'onion'), ('Chicken soup', 'salt'),
          ('Ham and cheese sandwich', 'bread'), ('Ham and cheese sandwich', 'ham'),
          ('Ham and cheese sandwich', 'cheese'), ('Ham and cheese sandwich', 'butter'),
          ('Spaghetti Bolognese', 'spaghetti'), ('Spaghetti Bolognese', 'minced meat'),
          ('Spaghetti Bolognese', 'tomato'), ('Spaghetti Bolognese', 'onion'),
          ('Chocolate cake', 'flour'), ('Chocolate cake', 'egg'), ('Chocolate cake', 'milk'),
          ('Chocolate cake', 'cocoa'), ('Chocolate cake', 'sugar'))
         AS v(recipe, ingredient)
         JOIN recipes r ON r.title = v.recipe
         JOIN ingredients i ON i.name = v.ingredient;

-- days_ago: how many days before today the rating was given (popular = last 30 days)
INSERT INTO ratings (user_id, recipe_id, value, created_at, updated_at)
SELECT u.id, r.id, v.value, now() - make_interval(days => v.days_ago), now() - make_interval(days => v.days_ago)
FROM (VALUES
          ('jelena', 'Pancakes', 5, 2), ('ana', 'Pancakes', 5, 10), ('petar', 'Pancakes', 4, 20), ('user', 'Pancakes', 3, 60),
          ('marko', 'Chicken soup', 4, 5), ('ana', 'Chicken soup', 5, 15), ('petar', 'Chicken soup', 4, 25),
          ('marko', 'Ham and cheese sandwich', 4, 1), ('jelena', 'Ham and cheese sandwich', 4, 3),
          ('jelena', 'Spaghetti Bolognese', 5, 40), ('ana', 'Spaghetti Bolognese', 5, 45),
          ('petar', 'Spaghetti Bolognese', 5, 50), ('user', 'Spaghetti Bolognese', 3, 10))
         AS v(username, recipe, value, days_ago)
         JOIN users u ON u.username = v.username
         JOIN recipes r ON r.title = v.recipe;

-- marko's ingredients (for "What I can cook")
INSERT INTO pantry_items (user_id, ingredient_id, expiry_notified)
SELECT u.id, i.id, false
FROM users u
         JOIN ingredients i ON i.name IN ('egg', 'milk', 'flour', 'salt', 'bread', 'ham', 'cheese', 'butter')
WHERE u.username = 'marko';

-- US-6.B: recipe steps (preparation type is filtered through the steps)
INSERT INTO recipe_steps (recipe_id, step_order, title, description, preparation_type, duration_minutes)
SELECT r.id, v.step_order, v.title, v.description, v.preparation_type, v.minutes
FROM (VALUES
          ('Pancakes', 1, 'Make the batter', 'Mix flour, milk, eggs and salt until smooth.', 'NO_COOKING', 5),
          ('Pancakes', 2, 'Fry the pancakes', 'Fry thin pancakes on a hot pan, about a minute per side.', 'FRYING', 15),
          ('Chicken soup', 1, 'Prepare the vegetables', 'Peel and chop the carrot and onion.', 'NO_COOKING', 10),
          ('Chicken soup', 2, 'Cook the soup', 'Cook the chicken and vegetables in salted water.', 'BOILING', 50),
          ('Ham and cheese sandwich', 1, 'Make the sandwich', 'Butter the bread and add ham and cheese.', 'NO_COOKING', NULL),
          ('Spaghetti Bolognese', 1, 'Fry the meat', 'Fry the minced meat with chopped onion.', 'FRYING', 10),
          ('Spaghetti Bolognese', 2, 'Make the sauce', 'Add tomato and let it simmer.', 'STEWING', 25),
          ('Spaghetti Bolognese', 3, 'Cook the spaghetti', 'Cook the spaghetti in salted water.', 'BOILING', 10),
          ('Chocolate cake', 1, 'Make the batter', 'Mix flour, eggs, milk, cocoa and sugar.', 'NO_COOKING', 15),
          ('Chocolate cake', 2, 'Bake the cake', 'Bake at 180 degrees.', 'BAKING', 45),
          ('Chocolate cake', 3, 'Cool the cake', 'Let the cake cool before serving.', 'OTHER', NULL))
         AS v(recipe, step_order, title, description, preparation_type, minutes)
         JOIN recipes r ON r.title = v.recipe;