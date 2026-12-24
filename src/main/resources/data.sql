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
-- =====================================================================
-- US-3.3 / US-14 test data for KT2 (Nikolina): category requests in every status and notifications
-- =====================================================================

-- category created by the accepted request below
INSERT INTO ingredient_categories (name) VALUES ('legumes');

INSERT INTO category_proposals (proposer_id, item_name, proposed_category_name, explanation, status,
                                suggested_category_id, admin_response, created_at, resolved_at)
SELECT u.id, v.item, v.category, v.explanation, v.status,
       (SELECT c.id FROM ingredient_categories c WHERE c.name = v.suggested),
       v.response, now() - make_interval(hours => v.hours_ago),
       CASE WHEN v.status = 'PENDING' THEN NULL ELSE now() - make_interval(hours => v.hours_ago - 2) END
FROM (VALUES
          ('user',   'Tofu',        'Plant proteins',    'Tofu does not fit any existing category.', 'PENDING',               NULL,      NULL, 2),
          ('marko',  'Oat milk',    'Milk alternatives', 'Plant-based milks need their own category.', 'PENDING',             NULL,      NULL, 5),
          ('jelena', 'Chia seeds',  'Seeds',             'Seeds are not nuts.',                      'PENDING',               NULL,      NULL, 9),
          ('ana',    'Basil',       'Fresh herbs',       'Fresh herbs are different from dried spices.', 'PENDING',           NULL,      NULL, 20),
          ('petar',  'Honey',       'Sweeteners',        NULL,                                       'PENDING',               NULL,      NULL, 26),
          ('marko',  'Olive oil',   'Oils and fats',     'Needed for almost every recipe.',          'PENDING',               NULL,      NULL, 30),
          ('jelena', 'Soy sauce',   'Sauces',            NULL,                                       'PENDING',               NULL,      NULL, 48),
          ('petar',  'Lentils',     'legumes',           'Beans, lentils and chickpeas.',            'ACCEPTED',              'legumes', 'Good idea, the category was added.', 72),
          ('user',   'Chips',       'Junk food',         NULL,                                       'REJECTED',              NULL,      'This is not an ingredient category.', 96),
          ('user',   'Almond',      'Dry fruits',        'Almonds are dried fruit.',                 'ALTERNATIVE_SUGGESTED', 'nuts',    'Almonds already belong to the nuts category.', 120))
         AS v(username, item, category, explanation, status, suggested, response, hours_ago)
         JOIN users u ON u.username = v.username;

INSERT INTO notifications (recipient_id, type, message, is_read, target_type, target_id, created_at)
SELECT u.id, v.type, v.message, v.is_read, 'CATEGORY_PROPOSAL', p.id, p.created_at + make_interval(mins => v.minutes_after)
FROM (VALUES
          ('admin', 'Tofu',      'CATEGORY_PROPOSAL_CREATED',  'user proposed a new category "Plant proteins" for Tofu.',        false, 0),
          ('admin', 'Oat milk',  'CATEGORY_PROPOSAL_CREATED',  'marko proposed a new category "Milk alternatives" for Oat milk.', false, 0),
          ('admin', 'Chia seeds','CATEGORY_PROPOSAL_CREATED',  'jelena proposed a new category "Seeds" for Chia seeds.',          false, 0),
          ('admin', 'Basil',     'CATEGORY_PROPOSAL_CREATED',  'ana proposed a new category "Fresh herbs" for Basil.',            true,  0),
          ('admin', 'Honey',     'CATEGORY_PROPOSAL_CREATED',  'petar proposed a new category "Sweeteners" for Honey.',           true,  0),
          ('admin', 'Lentils',   'CATEGORY_PROPOSAL_CREATED',  'petar proposed a new category "legumes" for Lentils.',            true,  0),
          ('petar', 'Lentils',   'CATEGORY_PROPOSAL_RESOLVED', 'Your request for the category "legumes" was accepted.',           false, 120),
          ('user',  'Chips',     'CATEGORY_PROPOSAL_RESOLVED', 'Your request for the category "Junk food" was rejected.',         true,  120),
          ('user',  'Almond',    'CATEGORY_PROPOSAL_RESOLVED', 'For your request "Dry fruits" the administrator suggested the existing category "nuts".', false, 120))
         AS v(username, item, type, message, is_read, minutes_after)
         JOIN users u ON u.username = v.username
         JOIN category_proposals p ON p.item_name = v.item;
-- =====================================================================
-- KT2 test data (Nikolina): five more recipes for marko (7 in total, for pagination) and photos for all seed recipes.
-- The photos are in resources/seed-images/recipes and are copied to uploads/seed/recipes on startup (SeedImageInitializer).
-- =====================================================================

INSERT INTO recipes (title, author_id, meal_type_id, dish_type_id, servings, prep_time_minutes, created_at, updated_at)
SELECT v.title, u.id, m.id, d.id, v.servings, v.minutes, now() - make_interval(days => v.days_ago), now() - make_interval(days => v.days_ago)
FROM (VALUES
          ('Omelette',         'marko', 'breakfast',   'vegetable dish', 1, 10, 3),
          ('Tomato soup',      'marko', 'lunch',       'soup',           4, 35, 12),
          ('Pizza margherita', 'marko', 'dinner',      'pizza',          2, 40, 18),
          ('Chicken stew',     'marko', 'main course', 'stew',           4, 70, 25),
          ('Butter cookies',   'marko', 'dessert',     'bakery product', 6, 45, 35))
         AS v(title, author, meal_type, dish_type, servings, minutes, days_ago)
         JOIN users u ON u.username = v.author
         JOIN meal_types m ON m.name = v.meal_type
         JOIN dish_types d ON d.name = v.dish_type;

INSERT INTO recipe_diet_types (recipe_id, diet_type_id)
SELECT r.id, d.id
FROM (VALUES
          ('Omelette', 'vegetarian'),
          ('Tomato soup', 'vegetarian'),
          ('Pizza margherita', 'vegetarian'),
          ('Chicken stew', 'non-lenten'),
          ('Butter cookies', 'vegetarian'))
         AS v(recipe, diet)
         JOIN recipes r ON r.title = v.recipe
         JOIN diet_types d ON d.name = v.diet;

INSERT INTO recipe_ingredients (recipe_id, ingredient_id)
SELECT r.id, i.id
FROM (VALUES
          ('Omelette', 'egg'), ('Omelette', 'milk'), ('Omelette', 'cheese'), ('Omelette', 'salt'),
          ('Tomato soup', 'tomato'), ('Tomato soup', 'onion'), ('Tomato soup', 'butter'), ('Tomato soup', 'salt'),
          ('Pizza margherita', 'flour'), ('Pizza margherita', 'tomato'), ('Pizza margherita', 'cheese'), ('Pizza margherita', 'salt'),
          ('Chicken stew', 'chicken'), ('Chicken stew', 'carrot'), ('Chicken stew', 'onion'), ('Chicken stew', 'salt'),
          ('Butter cookies', 'flour'), ('Butter cookies', 'butter'), ('Butter cookies', 'sugar'), ('Butter cookies', 'egg'))
         AS v(recipe, ingredient)
         JOIN recipes r ON r.title = v.recipe
         JOIN ingredients i ON i.name = v.ingredient;

INSERT INTO recipe_steps (recipe_id, step_order, title, description, preparation_type, duration_minutes)
SELECT r.id, v.step_order, v.title, v.description, v.preparation_type, v.minutes
FROM (VALUES
          ('Omelette', 1, 'Whisk the eggs', 'Whisk the eggs with milk and a pinch of salt.', 'NO_COOKING', 2),
          ('Omelette', 2, 'Fry the omelette', 'Fry on butter and add grated cheese before folding.', 'FRYING', 6),
          ('Tomato soup', 1, 'Fry the onion', 'Fry the chopped onion on butter until soft.', 'FRYING', 5),
          ('Tomato soup', 2, 'Cook the soup', 'Add chopped tomatoes and water and cook, then blend.', 'BOILING', 25),
          ('Pizza margherita', 1, 'Make the dough', 'Mix flour, water and salt and let the dough rest.', 'NO_COOKING', 15),
          ('Pizza margherita', 2, 'Bake the pizza', 'Spread tomato and cheese over the dough and bake at 230 degrees.', 'BAKING', 15),
          ('Chicken stew', 1, 'Brown the chicken', 'Fry the chicken pieces with chopped onion.', 'FRYING', 10),
          ('Chicken stew', 2, 'Stew', 'Add carrot and water and let it simmer until tender.', 'STEWING', 55),
          ('Butter cookies', 1, 'Make the dough', 'Mix butter, sugar, egg and flour into a smooth dough.', 'NO_COOKING', 10),
          ('Butter cookies', 2, 'Bake the cookies', 'Shape the cookies and bake at 180 degrees.', 'BAKING', 15),
          ('Butter cookies', 3, 'Cool the cookies', 'Let the cookies cool on a rack.', 'OTHER', NULL))
         AS v(recipe, step_order, title, description, preparation_type, minutes)
         JOIN recipes r ON r.title = v.recipe;

-- photos: one main photo for every seed recipe
INSERT INTO images (path, content_type, uploaded_by_id, created_at)
SELECT '/uploads/seed/recipes/' || v.file, 'image/jpeg', r.author_id, r.created_at
FROM (VALUES
          ('Pancakes', 'pancakes.jpg'),
          ('Chicken soup', 'chicken-soup.jpg'),
          ('Ham and cheese sandwich', 'ham-cheese-sandwich.jpg'),
          ('Spaghetti Bolognese', 'spaghetti-bolognese.jpg'),
          ('Chocolate cake', 'chocolate-cake.jpg'),
          ('Omelette', 'omelette.jpg'),
          ('Tomato soup', 'tomato-soup.jpg'),
          ('Pizza margherita', 'pizza-margherita.jpg'),
          ('Chicken stew', 'chicken-stew.jpg'),
          ('Butter cookies', 'butter-cookies.jpg'))
         AS v(recipe, file)
         JOIN recipes r ON r.title = v.recipe;

UPDATE recipes r
SET main_image_id = i.id
FROM images i
WHERE i.path = '/uploads/seed/recipes/' || CASE r.title
          WHEN 'Pancakes' THEN 'pancakes.jpg'
          WHEN 'Chicken soup' THEN 'chicken-soup.jpg'
          WHEN 'Ham and cheese sandwich' THEN 'ham-cheese-sandwich.jpg'
          WHEN 'Spaghetti Bolognese' THEN 'spaghetti-bolognese.jpg'
          WHEN 'Chocolate cake' THEN 'chocolate-cake.jpg'
          WHEN 'Omelette' THEN 'omelette.jpg'
          WHEN 'Tomato soup' THEN 'tomato-soup.jpg'
          WHEN 'Pizza margherita' THEN 'pizza-margherita.jpg'
          WHEN 'Chicken stew' THEN 'chicken-stew.jpg'
          WHEN 'Butter cookies' THEN 'butter-cookies.jpg'
      END;
-- =====================================================================
-- KT2 test data (Nikolina) for US-9 / US-9.1: comments, reports in every status and report notifications
-- =====================================================================

-- days_ago: how many days before today the comment was written
INSERT INTO comments (recipe_id, author_id, text, created_at, updated_at)
SELECT r.id, u.id, v.text, now() - make_interval(days => v.days_ago), now() - make_interval(days => v.days_ago)
FROM (VALUES
          ('Chicken soup',        'marko',  'Great soup, my whole family loved it!', 4),
          ('Pancakes',            'ana',    'I added a bit of vanilla, they were perfect.', 6),
          ('Omelette',            'user',   'Quick and easy breakfast.', 2),
          ('Spaghetti Bolognese', 'petar',  'Buy cheap pans at www.best-pans-sale.example, 70% off!!!', 1),
          ('Pizza margherita',    'jelena', 'This recipe is stupid and so is everyone who cooks it.', 1))
         AS v(recipe, author, text, days_ago)
         JOIN recipes r ON r.title = v.recipe
         JOIN users u ON u.username = v.author;

-- target: recipe title, beginning of the comment text, or photo file name
INSERT INTO reports (reporter_id, target_type, target_id, reason, status, rejection_reason, created_at, resolved_at)
SELECT u.id, v.target_type,
       CASE v.target_type
           WHEN 'RECIPE'  THEN (SELECT r.id FROM recipes r WHERE r.title = v.target)
           WHEN 'COMMENT' THEN (SELECT c.id FROM comments c WHERE c.text LIKE v.target || '%')
           WHEN 'IMAGE'   THEN (SELECT i.id FROM images i WHERE i.path = '/uploads/seed/recipes/' || v.target)
       END,
       v.reason, v.status, v.rejection, now() - make_interval(hours => v.hours_ago),
       CASE WHEN v.status = 'NEW' THEN NULL ELSE now() - make_interval(hours => v.hours_ago - 3) END
FROM (VALUES
          ('user',   'COMMENT', 'Buy cheap pans',           'The comment is spam with an advertising link.',      'NEW',       NULL, 3),
          ('jelena', 'COMMENT', 'Buy cheap pans',           'Advertising, not a comment about the recipe.',      'NEW',       NULL, 5),
          ('ana',    'COMMENT', 'This recipe is stupid',    'Offensive language towards other users.',           'NEW',       NULL, 8),
          ('user',   'RECIPE',  'Ham and cheese sandwich',  'This is not a real recipe, it has only one step.',  'NEW',       NULL, 12),
          ('marko',  'IMAGE',   'chocolate-cake.jpg',       'The photo is copied from another website.',         'NEW',       NULL, 20),
          ('petar',  'RECIPE',  'Butter cookies',           'The baking time in the steps is wrong.',            'NEW',       NULL, 30),
          ('user',   'RECIPE',  'Chicken stew',             'The recipe is missing the amount of water.',        'ACCEPTED',  NULL, 50),
          ('user',   'RECIPE',  'Pancakes',                 'I do not like this recipe.',                        'REJECTED',  'Not liking a recipe is not a reason for a report.', 70),
          ('user',   'IMAGE',   'spaghetti-bolognese.jpg',  'Wrong photo for this recipe.',                      'WITHDRAWN', NULL, 90))
         AS v(reporter, target_type, target, reason, status, rejection, hours_ago)
         JOIN users u ON u.username = v.reporter;

INSERT INTO notifications (recipient_id, type, message, is_read, target_type, target_id, created_at)
SELECT u.id, v.type, v.message, v.is_read, 'REPORT', rp.id, rp.created_at + make_interval(mins => v.minutes_after)
FROM (VALUES
          ('admin', 'The comment is spam',      'REPORT_CREATED',  'user reported a comment.',                         false, 0),
          ('admin', 'Advertising, not',         'REPORT_CREATED',  'jelena reported a comment.',                       false, 0),
          ('admin', 'Offensive language',       'REPORT_CREATED',  'ana reported a comment.',                          false, 0),
          ('admin', 'This is not a real',       'REPORT_CREATED',  'user reported the recipe "Ham and cheese sandwich".', true, 0),
          ('admin', 'The photo is copied',      'REPORT_CREATED',  'marko reported an image.',                         true,  0),
          ('admin', 'The baking time',          'REPORT_CREATED',  'petar reported the recipe "Butter cookies".',      true,  0),
          ('user',  'The recipe is missing',    'REPORT_RESOLVED', 'Your report of the recipe "Chicken stew" was accepted.', false, 180),
          ('user',  'I do not like',            'REPORT_RESOLVED', 'Your report of the recipe "Pancakes" was rejected: Not liking a recipe is not a reason for a report.', true, 180))
         AS v(username, reason_start, type, message, is_read, minutes_after)
         JOIN users u ON u.username = v.username
         JOIN reports rp ON rp.reason LIKE v.reason_start || '%';
