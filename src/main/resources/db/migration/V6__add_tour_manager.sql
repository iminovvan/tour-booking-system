ALTER TABLE tours
ADD COLUMN manager_id BIGINT REFERENCES users(id);

-- Existing tours belong to the seeded demo manager so they remain visible in the manager dashboard.
UPDATE tours
SET manager_id = (
    SELECT id
    FROM users
    WHERE email = 'manager@example.com'
)
WHERE manager_id IS NULL;

ALTER TABLE tours
ALTER COLUMN manager_id SET NOT NULL;
