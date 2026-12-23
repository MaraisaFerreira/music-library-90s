create table songs
(
    id           bigint primary key generated always as identity,
    track        varchar(150) not null,
    video_url    varchar(500) not null unique,
    track_number INT default 0,
    lyrics       TEXT         not null,
    album_id     bigint       not null,

    constraint fk_album_id
        FOREIGN KEY (album_id) references albums (id) on delete cascade,

    constraint ch_track_valid
        check (track_number between 0 and 100),

    constraint unq_track_and_album
        unique (track, album_id)
);