CREATE TABLE employees
(
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    firsts_name  VARCHAR(60) NOT NULL,
    second_name  VARCHAR(60),
    surname      VARCHAR(60) NOT NULL,
    surname_2    VARCHAR(60),
    age          INT         NOT NULL,
    gender       VARCHAR(10) NOT NULL,
    birthdate   DATE        NOT NULL,
    job_position VARCHAR(80),
    hire_date    DATETIME    NOT NULL,
    created_at   DATETIME    NOT NULL,
    updated_at   DATETIME,
    active       BOOLEAN     NOT NULL
);