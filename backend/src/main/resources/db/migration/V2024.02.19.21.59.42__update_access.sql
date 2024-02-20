CREATE TABLE public.user_access (
  id bigserial NOT NULL,
  user_id bigint NULL,
  client_id bigint NULL,
  access_at timestamp NOT NULL DEFAULT now(),
  CONSTRAINT user_access_pkey PRIMARY KEY (id)
);
