create table artists
(
    id          bigint primary key generated always as identity,
    name        varchar(100) not null unique,
    picture_url varchar(500) not null unique
);
