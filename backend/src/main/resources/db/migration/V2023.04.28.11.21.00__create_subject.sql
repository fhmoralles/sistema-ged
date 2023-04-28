create table "subject"
(
    id         bigserial NOT NULL,
    name     varchar(200) not null,
    created_by  bigint not null,
    created_at  timestamp not null,
    updated_By  bigint null,
    updated_At  timestamp null,
    PRIMARY KEY  (id)
);
ALTER TABLE "subject" ADD CONSTRAINT fk_subject_creator_id FOREIGN KEY (created_by) REFERENCES "user"(id);
ALTER TABLE "subject" ADD CONSTRAINT fk_subject_updator_id FOREIGN KEY (updated_By) REFERENCES "user"(id);

create table "news_subject"
(
    id          bigserial not null unique primary key,
    news_id bigserial not null,
    subject_id  bigserial not null,
    CONSTRAINT fk_news_subject_news_id FOREIGN KEY (news_id) REFERENCES "news" (id),
    CONSTRAINT fk_news_subject_subject_id FOREIGN KEY (subject_id) REFERENCES "subject" (id)
);

create table "client_subject"
(
    id          bigserial not null unique primary key,
    client_id bigserial not null,
    subject_id  bigserial not null,
    CONSTRAINT fk_client_subject_client_id FOREIGN KEY (client_id) REFERENCES "client" (id),
    CONSTRAINT fk_client_subject_subject_id FOREIGN KEY (subject_id) REFERENCES "subject" (id)
);
