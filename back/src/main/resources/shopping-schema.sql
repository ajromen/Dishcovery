
ALTER TABLE shopping_list ALTER COLUMN shopping_date DROP NOT NULL;
UPDATE shopping_list SET archived = false WHERE archived IS NULL;
ALTER TABLE shopping_list ALTER COLUMN archived SET DEFAULT false;
