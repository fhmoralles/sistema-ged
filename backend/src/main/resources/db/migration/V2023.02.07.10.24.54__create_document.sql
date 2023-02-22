create table document
(
    id          bigserial NOT NULL,
    name        varchar(200) not null,
    description varchar(200) not null,
    revision    varchar(20) not null,
    category_id bigint not null,
    client_id   bigint null,
    comments    boolean null default true,
    created_by  bigint not null,
    created_at  timestamp not null,
    updated_By  bigint null,
    updated_At  timestamp null,
    PRIMARY KEY  (id)
);

ALTER TABLE document ADD CONSTRAINT fk_document_creator_id FOREIGN KEY (created_by) REFERENCES "user"(id);
ALTER TABLE document ADD CONSTRAINT fk_document_updater_id FOREIGN KEY (updated_By) REFERENCES "user"(id);
ALTER TABLE document ADD CONSTRAINT fk_document_category_id FOREIGN KEY (category_id) REFERENCES category(id);
ALTER TABLE document ADD CONSTRAINT fk_document_client_id FOREIGN KEY (client_id) REFERENCES client(id);

create table document_file
(
    id          bigserial not null unique primary key,
    document_id bigserial not null,
    file_id     bigserial not null,
    CONSTRAINT fk_document_file_document_id FOREIGN KEY (document_id) REFERENCES document (id),
    CONSTRAINT fk_document_file_file_id FOREIGN KEY (file_id) REFERENCES sys_file (id)
);
