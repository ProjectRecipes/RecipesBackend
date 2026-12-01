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