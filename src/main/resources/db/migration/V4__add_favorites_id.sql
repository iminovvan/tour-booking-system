ALTER TABLE favorites
DROP CONSTRAINT favorites_pkey;

ALTER TABLE favorites
ADD COLUMN id BIGSERIAL PRIMARY KEY;

ALTER TABLE favorites
ADD CONSTRAINT favorites_user_id_tour_id_key UNIQUE (user_id, tour_id);
