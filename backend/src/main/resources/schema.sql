create table if not exists users (
    user_id serial primary key,
    username varchar(50) not null unique,
    name varchar(75) not null,
    last_name varchar(75) not null,
    mail varchar(100) not null unique,
    password varchar(100) not null,
    phone varchar(30) not null,
    promotions boolean default false,
    rol varchar(20) not null
);
