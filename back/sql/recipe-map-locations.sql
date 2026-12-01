-- Run manually in DBeaver after rebuilding/restarting the backend.
-- Hibernate adds nullable latitude/longitude columns to location (ddl-auto=update).
-- Existing recipes and locations are preserved. Coordinates are never invented.
-- First run this SELECT to find the location IDs used by your recipes:
SELECT l.id AS location_id,
       c.name AS country,
       rg.name AS region,
       ct.name AS city,
       l.latitude,
       l.longitude,
       COUNT(r.id) AS recipe_count
FROM location l
JOIN country c ON c.id = l.country_id
LEFT JOIN region rg ON rg.id = l.region_id
LEFT JOIN city ct ON ct.id = l.city_id
LEFT JOIN recipe r ON r.location_id = l.id
GROUP BY l.id, c.name, rg.name, ct.name
ORDER BY l.id;

-- To set coordinates, uncomment and execute only the UPDATE below.
-- DBeaver asks for the three named parameters. Use verified coordinates.
-- A location shared by multiple recipes places them at the same marker.
-- For city-level locations, use the city center; it is not a kitchen address.
-- latitude: -90 to 90; longitude: -180 to 180.
-- UPDATE location
-- SET latitude = CAST(:latitude AS double precision),
--     longitude = CAST(:longitude AS double precision)
-- WHERE id = :location_id
--   AND CAST(:latitude AS double precision) BETWEEN -90 AND 90
--   AND CAST(:longitude AS double precision) BETWEEN -180 AND 180;

-- Alternatively, an authenticated administrator can use:
-- PUT /api/admin/locations/{id}/coordinates
-- JSON body: {"latitude": <number>, "longitude": <number>}
-- Invalid coordinates return HTTP 400; a missing location returns HTTP 404.
-- Refresh the homepage after saving coordinates.
