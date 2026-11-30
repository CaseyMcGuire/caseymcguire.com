-- modify "users" table
ALTER TABLE "users" ALTER COLUMN "role" TYPE text, ALTER COLUMN "password" TYPE text;
-- modify "workout_set" table
ALTER TABLE "workout_set" ALTER COLUMN "unit_of_mass" TYPE text;
