drop table if exists comments;
drop table if exists books;

create table if not exists books (
    id identity primary key,
    title varchar(255) not null,
    author varchar(255) not null,
    pub_year int not null
);

create table if not exists comments (
    id identity primary key,
    book_id bigint not null,
    author varchar(64) not null,
    text varchar(1000) not null,
    created_at timestamp not null default current_timestamp,
    constraint fk_book foreign key (book_id) references books(id) on delete cascade
);

insert into books(title, author, pub_year)
values ('Test Book', 'Test Author', 2024);

insert into books(title, author, pub_year)
values ('Effective Java', 'Joshua Bloch', 2018);

insert into books(title, author, pub_year)
values ('Java Concurrency in Practice', 'Brian Goetz', 2006);

insert into books(title, author, pub_year)
values ('', 'Unknown Author', -1);

