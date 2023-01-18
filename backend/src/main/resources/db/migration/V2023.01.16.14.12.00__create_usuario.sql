create table usuario
(
    id         bigserial NOT NULL,
    email      varchar(100) not null unique,
    senha varchar(255) not null,
    role varchar NULL,
    PRIMARY KEY  (id)
);
