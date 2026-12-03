CREATE DATABASE IF NOT EXISTS dawi_t2_mamani_allen
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE dawi_t2_mamani_allen;

CREATE TABLE IF NOT EXISTS libros (
    id BIGINT NOT NULL AUTO_INCREMENT,
    titulo VARCHAR(150) NOT NULL,
    autor VARCHAR(100) NOT NULL,
    isbn VARCHAR(150) NOT NULL,
    stock INT NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_libros_isbn UNIQUE (isbn),
    CONSTRAINT ck_libros_stock CHECK (stock >= 0)
) ENGINE=InnoDB;
