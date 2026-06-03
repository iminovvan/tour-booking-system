CREATE TABLE tour_statuses (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE
);

INSERT INTO tour_statuses (name)
VALUES ('PENDING'), ('APPROVED'), ('REJECTED');

ALTER TABLE tours
ADD COLUMN status_id BIGINT REFERENCES tour_statuses(id);

UPDATE tours
SET status_id = (
    SELECT id
    FROM tour_statuses
    WHERE name = 'APPROVED'
);

ALTER TABLE tours
ALTER COLUMN status_id SET NOT NULL;

ALTER TABLE tours
DROP COLUMN is_active;