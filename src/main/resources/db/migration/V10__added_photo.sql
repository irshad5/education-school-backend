ALTER TABLE public.students
    ADD COLUMN IF NOT EXISTS photo_content_type VARCHAR(100),
    ADD COLUMN IF NOT EXISTS photo_data BYTEA;