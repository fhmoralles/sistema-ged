CREATE TABLE public.notification (
  id bigserial NOT NULL,
  notification_type varchar(16) NOT NULL,
  notification_date timestamp NOT NULL DEFAULT now(),
  title varchar(128) NOT NULL,
  content text NOT NULL,
  read_confirmation bool NULL DEFAULT false,
  user_id bigint NULL,
  accession_id bigint NULL,
  scheduling_id bigint NULL,
  CONSTRAINT notificacao_pkey PRIMARY KEY (id) );
