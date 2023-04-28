create table "news_read"
(
    id  bigserial not null unique primary key,
    news_id bigserial not null,
    user_id  bigserial not null,
    unique(news_id, user_id), 
    CONSTRAINT fk_news_read_news_id FOREIGN KEY (news_id) REFERENCES "news" (id),
    CONSTRAINT fk_news_read_user_read_id FOREIGN KEY (user_id) REFERENCES "user" (id)
);