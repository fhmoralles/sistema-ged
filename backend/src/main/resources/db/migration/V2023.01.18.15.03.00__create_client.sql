create table client
(
    id         bigserial NOT NULL,
    social_name      varchar(200) not null,
    trade_name varchar(255) not null,
    type varchar(20) not null,
    cnpj_cpf varchar(20) not null unique,
    inspection_info varchar(255),
    cep varchar(8),
    address varchar(200),
    number varchar(20),
    neighborhood varchar(200),
    city varchar(200),
    state varchar(2),
    complement varchar(200),
    phone varchar(20),
    cellphone varchar(20),
    image varchar(200),
    active boolean not null default true,
    PRIMARY KEY  (id)
);
