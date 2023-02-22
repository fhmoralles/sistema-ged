create table category
(
    id bigserial not null,
    name varchar(200) not null,
    type varchar(20) not null,
    category_hierarchy bigint null,
    PRIMARY KEY  (id)
);

ALTER TABLE category ADD CONSTRAINT fk_category_hierarchy_id FOREIGN KEY (category_hierarchy) REFERENCES category(id);
