create table albums
(
    id        bigint primary key generated always as identity,
    name      varchar(100) not null,
    release_year integer not null,
    cover_url varchar(500) not null unique,
    artist_id bigint       not null,

    constraint fk_artist
        foreign key (artist_id) references artists (id) on delete cascade,

    constraint unique_name_and_artist
        unique (name, artist_id),

    constraint ch_valid_release
        check (release_year between 1990 and 1999)
);
