create table "news"
(
    id         bigserial NOT NULL,
    title     varchar(200) not null,
    description     text not null,
    image    varchar(100) null,
    created_by  bigint not null,
    created_at  timestamp not null,
    updated_By  bigint null,
    updated_At  timestamp null,
    PRIMARY KEY  (id)
);
ALTER TABLE "news" ADD CONSTRAINT fk_news_creator_id FOREIGN KEY (created_by) REFERENCES "user"(id);

create table "news_client"
(
    id          bigserial not null unique primary key,
    news_id bigserial not null,
    client_id  bigserial not null,
    CONSTRAINT fk_news_client_news_id FOREIGN KEY (news_id) REFERENCES "news" (id),
    CONSTRAINT fk_new_client_client_id FOREIGN KEY (client_id) REFERENCES "client" (id)
);
