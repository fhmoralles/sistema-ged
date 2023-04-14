ALTER TABLE public.document_file ALTER COLUMN document_id TYPE bigint USING document_id::bigint;
ALTER TABLE public.document_file ALTER COLUMN document_id DROP DEFAULT;
ALTER TABLE public.document_file ALTER COLUMN file_id TYPE bigint USING file_id::bigint;
ALTER TABLE public.document_file ALTER COLUMN file_id DROP DEFAULT;

ALTER TABLE public.sys_file ALTER COLUMN "size" TYPE int USING "size"::int;
ALTER TABLE public.sys_file ALTER COLUMN "size" DROP DEFAULT;
