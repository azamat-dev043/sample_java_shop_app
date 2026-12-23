INSERT INTO products (name, price, stock)
SELECT * FROM (VALUES ('Notebook', 2.50, 40), ('Coffee mug', 7.00, 25),
  ('Backpack', 29.90, 10), ('Desk lamp', 18.00, 8))
WHERE NOT EXISTS (SELECT 1 FROM products);
