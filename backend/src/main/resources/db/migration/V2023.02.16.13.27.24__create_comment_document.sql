create table document_comment
(
    id           bigserial not null unique primary key,
    comment text not null,
    document_id  bigint not null,
    created_by  bigint not null,
    created_at  timestamp not null,
    CONSTRAINT fk_document_comment_document_id FOREIGN KEY (document_id) REFERENCES document (id)
);

ALTER TABLE document_comment ADD CONSTRAINT fk_document_comment_creator_id FOREIGN KEY (created_by) REFERENCES "user"(id);
