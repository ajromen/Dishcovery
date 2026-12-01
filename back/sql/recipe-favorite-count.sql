-- Run manually on an existing database before starting the merged backend.
-- Hibernate cannot add a NOT NULL column without a default to populated recipe tables.
BEGIN;

ALTER TABLE recipe
    ADD COLUMN IF NOT EXISTS favorite_count integer DEFAULT 0;

-- Initialize only missing counts from the existing saved-recipe relationships.
UPDATE recipe r
SET favorite_count = (
    SELECT COUNT(*)::integer
    FROM user_liked_recipe liked
    WHERE liked.recipe_id = r.id
)
WHERE r.favorite_count IS NULL OR r.favorite_count = 0;

ALTER TABLE recipe ALTER COLUMN favorite_count SET DEFAULT 0;
ALTER TABLE recipe ALTER COLUMN favorite_count SET NOT NULL;

COMMIT;
