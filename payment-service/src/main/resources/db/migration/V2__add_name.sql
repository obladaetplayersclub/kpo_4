-- Добавляем поле name в таблицу accounts
ALTER TABLE accounts ADD COLUMN name VARCHAR(255);

-- Создаём уникальный индекс по имени
CREATE UNIQUE INDEX accounts_name_idx ON accounts (name) WHERE name IS NOT NULL;

