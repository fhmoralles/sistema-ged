create table sys_file
(
    id         bigserial    not null unique primary key,
    name       varchar(255) not null,
    type       varchar(20)  not null,
    "size"     bigserial    not null,
    object_key varchar(255) not null,
    created_by bigint       not null,
    created_at timestamp    not null
);


ALTER TABLE sys_file ADD CONSTRAINT fk_sys_file_creator_id FOREIGN KEY (created_by) REFERENCES "user"(id);
