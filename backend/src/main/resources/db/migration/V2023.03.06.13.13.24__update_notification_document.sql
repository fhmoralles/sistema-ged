ALTER TABLE document ADD COLUMN notified_at timestamp;
ALTER TABLE document_file ADD COLUMN uploaded_at timestamp not null default NOW();

create table document_file_user
(
    id           bigserial not null unique primary key,
    document_file_id  bigint not null,
    user_id  bigint not null,
    clicked_at timestamp not null,
    CONSTRAINT fk_document_file_user_file_id FOREIGN KEY (document_file_id) REFERENCES document_file (id),
    CONSTRAINT fk_document_file_user_user_id FOREIGN KEY (document_user_id) REFERENCES 'user' (id)
);
