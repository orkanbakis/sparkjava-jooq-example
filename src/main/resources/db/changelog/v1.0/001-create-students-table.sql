create table student
(
    id            serial
        primary key,
    first_name    varchar(100) not null,
    last_name     varchar(100) not null,
    email         varchar(255)
        unique,
    enrolled_date date default CURRENT_DATE
);

alter table student
    owner to root;

