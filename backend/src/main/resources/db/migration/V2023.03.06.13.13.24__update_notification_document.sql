ALTER TABLE document_file ADD COLUMN uploaded_at timestamp not null default NOW();
ALTER TABLE document_file ADD COLUMN notified_at timestamp;

create table document_file_notified
(
    id           bigserial not null unique primary key,
    document_file_id  bigint not null,
    user_id  bigint not null,
    notified_at timestamp null,
    CONSTRAINT fk_document_file_notified_document_file_id FOREIGN KEY (document_file_id) REFERENCES document_file (id),
    CONSTRAINT fk_document_file_notified_user_id FOREIGN KEY (user_id) REFERENCES "user" (id)
);

create table document_file_clicked
(
    id           bigserial not null unique primary key,
    document_file_id  bigint not null,
    user_id  bigint not null,
    clicked_at timestamp null,
    CONSTRAINT fk_document_file_clicked_document_file_id FOREIGN KEY (document_file_id) REFERENCES document_file (id),
    CONSTRAINT fk_document_file_clicked_user_id FOREIGN KEY (user_id) REFERENCES "user" (id)
);
