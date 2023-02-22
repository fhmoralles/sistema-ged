DROP TABLE IF EXISTS usuario;

create table "user"
(
    id         bigserial NOT NULL,
    name     varchar(200) not null,
    type     varchar(20) not null,
    email    varchar(100) not null unique,
    password varchar(255) not null,
    client_id  bigint null,
    active      boolean   not null default true,
    created_by  bigint not null,
    created_at  timestamp not null,
    updated_By  bigint null,
    updated_At  timestamp null,
    Last_Login  timestamp null,
    PRIMARY KEY  (id)
);

ALTER TABLE "user" ADD CONSTRAINT fk_user_creator_id FOREIGN KEY (created_by) REFERENCES "user"(id);
ALTER TABLE "user" ADD CONSTRAINT fk_user_updater_id FOREIGN KEY (updated_By) REFERENCES "user"(id);
ALTER TABLE "user" ADD CONSTRAINT fk_user_client_id FOREIGN KEY (updated_By) REFERENCES "user"(id);

create table "user_client"
(
    id          bigserial not null unique primary key,
    user_id bigserial not null,
    client_id  bigserial not null,
    CONSTRAINT fk_user_client_user_id FOREIGN KEY (user_id) REFERENCES "user" (id),
    CONSTRAINT fk_user_client_client_id FOREIGN KEY (client_id) REFERENCES "client" (id)
);
