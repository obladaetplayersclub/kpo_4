ALTER TABLE orders ADD COLUMN user_name VARCHAR(255);

CREATE INDEX orders_user_name_idx ON orders (user_name);

