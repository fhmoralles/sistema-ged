ALTER TABLE "user"
    ADD COLUMN disallow_download boolean NOT NULL DEFAULT false;

UPDATE "user"
SET disallow_download = false
WHERE disallow_download IS NULL;

