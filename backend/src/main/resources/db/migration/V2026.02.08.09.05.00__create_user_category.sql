create table "user_category"
(
    id          bigserial not null unique primary key,
    user_id bigserial not null,
    category_id  bigserial not null,
    CONSTRAINT fk_user_category_user_id FOREIGN KEY (user_id) REFERENCES "user" (id),
    CONSTRAINT fk_user_category_client_id FOREIGN KEY (category_id) REFERENCES "category" (id)
);
