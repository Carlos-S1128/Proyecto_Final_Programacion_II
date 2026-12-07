-- ---------------------------------------------------------------
-- Base de datos Sakila (version reducida) para el proyecto final
-- Programacion II - INF514
-- ---------------------------------------------------------------
CREATE DATABASE IF NOT EXISTS sakila DEFAULT CHARACTER SET utf8mb4;
USE sakila;
SET FOREIGN_KEY_CHECKS=0;
DROP TABLE IF EXISTS payment;
DROP TABLE IF EXISTS rental;
DROP TABLE IF EXISTS inventory;
DROP TABLE IF EXISTS customer;
DROP TABLE IF EXISTS staff;
DROP TABLE IF EXISTS store;
DROP TABLE IF EXISTS film_category;
DROP TABLE IF EXISTS film_actor;
DROP TABLE IF EXISTS film;
DROP TABLE IF EXISTS actor;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS language;
DROP TABLE IF EXISTS address;
DROP TABLE IF EXISTS city;
DROP TABLE IF EXISTS country;

CREATE TABLE country (
  country_id INT NOT NULL AUTO_INCREMENT,
  country VARCHAR(50) NOT NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_country PRIMARY KEY (country_id)
);

CREATE TABLE city (
  city_id INT NOT NULL AUTO_INCREMENT,
  city VARCHAR(50) NOT NULL,
  country_id INT NOT NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_city PRIMARY KEY (city_id),
  CONSTRAINT fk_city_country FOREIGN KEY (country_id) REFERENCES country (country_id)
);

CREATE TABLE address (
  address_id INT NOT NULL AUTO_INCREMENT,
  address VARCHAR(50) NOT NULL,
  address2 VARCHAR(50) NULL,
  district VARCHAR(20) NOT NULL,
  city_id INT NOT NULL,
  postal_code VARCHAR(10) NULL,
  phone VARCHAR(20) NOT NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_address PRIMARY KEY (address_id),
  CONSTRAINT fk_address_city FOREIGN KEY (city_id) REFERENCES city (city_id)
);

CREATE TABLE language (
  language_id INT NOT NULL AUTO_INCREMENT,
  name VARCHAR(20) NOT NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_language PRIMARY KEY (language_id)
);

CREATE TABLE category (
  category_id INT NOT NULL AUTO_INCREMENT,
  name VARCHAR(25) NOT NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_category PRIMARY KEY (category_id)
);

CREATE TABLE actor (
  actor_id INT NOT NULL AUTO_INCREMENT,
  first_name VARCHAR(45) NOT NULL,
  last_name VARCHAR(45) NOT NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_actor PRIMARY KEY (actor_id)
);

CREATE TABLE film (
  film_id INT NOT NULL AUTO_INCREMENT,
  title VARCHAR(128) NOT NULL,
  description VARCHAR(255) NULL,
  release_year INT NULL,
  language_id INT NOT NULL,
  original_language_id INT NULL,
  rental_duration SMALLINT NOT NULL DEFAULT 3,
  rental_rate DECIMAL(4,2) NOT NULL DEFAULT 4.99,
  length SMALLINT NULL,
  replacement_cost DECIMAL(5,2) NOT NULL DEFAULT 19.99,
  rating VARCHAR(10) NULL,
  special_features VARCHAR(100) NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_film PRIMARY KEY (film_id),
  CONSTRAINT fk_film_language FOREIGN KEY (language_id) REFERENCES language (language_id),
  CONSTRAINT fk_film_language_orig FOREIGN KEY (original_language_id) REFERENCES language (language_id)
);

CREATE TABLE film_actor (
  actor_id INT NOT NULL,
  film_id INT NOT NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_film_actor PRIMARY KEY (actor_id, film_id),
  CONSTRAINT fk_film_actor_actor FOREIGN KEY (actor_id) REFERENCES actor (actor_id),
  CONSTRAINT fk_film_actor_film FOREIGN KEY (film_id) REFERENCES film (film_id)
);

CREATE TABLE film_category (
  film_id INT NOT NULL,
  category_id INT NOT NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_film_category PRIMARY KEY (film_id, category_id),
  CONSTRAINT fk_film_category_film FOREIGN KEY (film_id) REFERENCES film (film_id),
  CONSTRAINT fk_film_category_category FOREIGN KEY (category_id) REFERENCES category (category_id)
);

CREATE TABLE store (
  store_id INT NOT NULL AUTO_INCREMENT,
  manager_staff_id INT NOT NULL,
  address_id INT NOT NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_store PRIMARY KEY (store_id),
  CONSTRAINT fk_store_address FOREIGN KEY (address_id) REFERENCES address (address_id)
);

CREATE TABLE staff (
  staff_id INT NOT NULL AUTO_INCREMENT,
  first_name VARCHAR(45) NOT NULL,
  last_name VARCHAR(45) NOT NULL,
  address_id INT NOT NULL,
  email VARCHAR(50) NULL,
  store_id INT NOT NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  username VARCHAR(16) NOT NULL,
  password VARCHAR(40) NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_staff PRIMARY KEY (staff_id),
  CONSTRAINT fk_staff_store FOREIGN KEY (store_id) REFERENCES store (store_id),
  CONSTRAINT fk_staff_address FOREIGN KEY (address_id) REFERENCES address (address_id)
);

ALTER TABLE store ADD CONSTRAINT fk_store_staff FOREIGN KEY (manager_staff_id) REFERENCES staff (staff_id);

CREATE TABLE customer (
  customer_id INT NOT NULL AUTO_INCREMENT,
  store_id INT NOT NULL,
  first_name VARCHAR(45) NOT NULL,
  last_name VARCHAR(45) NOT NULL,
  email VARCHAR(50) NULL,
  address_id INT NOT NULL,
  documento VARCHAR(13) NULL,
  active BOOLEAN NOT NULL DEFAULT TRUE,
  create_date DATETIME NOT NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_customer PRIMARY KEY (customer_id),
  CONSTRAINT fk_customer_store FOREIGN KEY (store_id) REFERENCES store (store_id),
  CONSTRAINT fk_customer_address FOREIGN KEY (address_id) REFERENCES address (address_id),
  CONSTRAINT uq_customer_documento UNIQUE (documento)
);

CREATE TABLE inventory (
  inventory_id INT NOT NULL AUTO_INCREMENT,
  film_id INT NOT NULL,
  store_id INT NOT NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_inventory PRIMARY KEY (inventory_id),
  CONSTRAINT fk_inventory_film FOREIGN KEY (film_id) REFERENCES film (film_id),
  CONSTRAINT fk_inventory_store FOREIGN KEY (store_id) REFERENCES store (store_id)
);

CREATE TABLE rental (
  rental_id INT NOT NULL AUTO_INCREMENT,
  rental_date DATETIME NOT NULL,
  inventory_id INT NOT NULL,
  customer_id INT NOT NULL,
  return_date DATETIME NULL,
  staff_id INT NOT NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_rental PRIMARY KEY (rental_id),
  CONSTRAINT fk_rental_inventory FOREIGN KEY (inventory_id) REFERENCES inventory (inventory_id),
  CONSTRAINT fk_rental_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
  CONSTRAINT fk_rental_staff FOREIGN KEY (staff_id) REFERENCES staff (staff_id)
);

CREATE TABLE payment (
  payment_id INT NOT NULL AUTO_INCREMENT,
  customer_id INT NOT NULL,
  staff_id INT NOT NULL,
  rental_id INT NULL,
  amount DECIMAL(5,2) NOT NULL,
  payment_date DATETIME NOT NULL,
  last_update DATETIME NOT NULL,
  CONSTRAINT pk_payment PRIMARY KEY (payment_id),
  CONSTRAINT fk_payment_customer FOREIGN KEY (customer_id) REFERENCES customer (customer_id),
  CONSTRAINT fk_payment_staff FOREIGN KEY (staff_id) REFERENCES staff (staff_id),
  CONSTRAINT fk_payment_rental FOREIGN KEY (rental_id) REFERENCES rental (rental_id)
);

-- Datos iniciales ------------------------------------------------

INSERT INTO country (country_id, country, last_update) VALUES (1, 'Republica Dominicana', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (2, 'Estados Unidos', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (3, 'Espana', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (4, 'Mexico', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (5, 'Colombia', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (6, 'Argentina', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (7, 'Chile', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (8, 'Peru', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (9, 'Canada', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (10, 'Francia', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (11, 'Italia', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (12, 'Brasil', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (13, 'Puerto Rico', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (14, 'Cuba', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (15, 'Venezuela', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (16, 'Ecuador', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (17, 'Uruguay', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (18, 'Panama', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (19, 'Costa Rica', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO country (country_id, country, last_update) VALUES (20, 'Bolivia', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));

INSERT INTO city (city_id, city, country_id, last_update) VALUES (1, 'Santo Domingo', 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (2, 'Santiago de los Caballeros', 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (3, 'La Romana', 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (4, 'San Pedro de Macoris', 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (5, 'Puerto Plata', 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (6, 'Higuey', 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (7, 'New York', 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (8, 'Los Angeles', 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (9, 'Miami', 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (10, 'Madrid', 3, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (11, 'Barcelona', 3, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (12, 'Ciudad de Mexico', 4, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (13, 'Bogota', 5, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (14, 'Medellin', 5, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (15, 'Buenos Aires', 6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (16, 'Santiago de Chile', 7, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (17, 'Lima', 8, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (18, 'Toronto', 9, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (19, 'Paris', 10, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (20, 'Roma', 11, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (21, 'Sao Paulo', 12, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (22, 'San Juan', 13, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (23, 'La Habana', 14, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (24, 'Caracas', 15, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (25, 'Quito', 16, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (26, 'Montevideo', 17, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (27, 'Ciudad de Panama', 18, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (28, 'San Jose', 19, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (29, 'La Paz', 20, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (30, 'Valencia', 15, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 400 DAY));

INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (1, 'Calle El Conde 45', NULL, 'Zona Colonial', 1, '10201', '809-555-0101', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (2, 'Avenida 27 de Febrero 320', NULL, 'Naco', 1, '10119', '809-555-0102', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (3, 'Calle Duarte 118', NULL, 'Los Prados', 1, '10125', '809-555-0103', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (4, 'Avenida Independencia 77', NULL, 'Gazcue', 1, '10205', '809-555-0104', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (5, 'Calle del Sol 210', NULL, 'Centro', 2, '51000', '829-555-0105', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (6, 'Avenida Estrella Sadhala 15', NULL, 'Los Jardines', 2, '51000', '829-555-0106', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (7, 'Calle Mella 9', NULL, 'Centro', 3, '22000', '809-555-0107', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (8, 'Avenida Francisco Alberto Caamano 88', NULL, 'Villa Caamano', 4, '21000', '809-555-0108', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (9, 'Calle 42 1500', NULL, 'Manhattan', 7, '10036', '212-555-0109', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (10, 'Sunset Boulevard 8800', NULL, 'Hollywood', 8, '90069', '310-555-0110', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (11, 'Brickell Avenue 1200', NULL, 'Brickell', 9, '33131', '305-555-0111', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (12, 'Gran Via 28', NULL, 'Centro', 10, '28013', '915-555-0112', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (13, 'Passeig de Gracia 55', NULL, 'Eixample', 11, '08007', '935-555-0113', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (14, 'Avenida Reforma 222', NULL, 'Cuauhtemoc', 12, '06600', '555-555-0114', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (15, 'Carrera 7 45-60', NULL, 'Chapinero', 13, '11001', '601-555-0115', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (16, 'Avenida Corrientes 1234', NULL, 'San Nicolas', 15, '1043', '115-555-0116', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (17, 'Calle Ahumada 80', NULL, 'Santiago Centro', 16, '8320000', '225-555-0117', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (18, 'Avenida Larco 500', NULL, 'Miraflores', 17, '15074', '145-555-0118', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 380 DAY));

INSERT INTO language (language_id, name, last_update) VALUES (1, 'English', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO language (language_id, name, last_update) VALUES (2, 'Italian', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO language (language_id, name, last_update) VALUES (3, 'Japanese', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO language (language_id, name, last_update) VALUES (4, 'Mandarin', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO language (language_id, name, last_update) VALUES (5, 'French', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO language (language_id, name, last_update) VALUES (6, 'German', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));

INSERT INTO category (category_id, name, last_update) VALUES (1, 'Action', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (2, 'Animation', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (3, 'Children', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (4, 'Classics', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (5, 'Comedy', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (6, 'Documentary', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (7, 'Drama', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (8, 'Family', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (9, 'Foreign', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (10, 'Games', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (11, 'Horror', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (12, 'Music', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (13, 'New', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (14, 'Sci-Fi', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (15, 'Sports', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));
INSERT INTO category (category_id, name, last_update) VALUES (16, 'Travel', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 350 DAY));

INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (1, 'PENELOPE', 'GUINESS', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (2, 'NICK', 'WAHLBERG', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (3, 'ED', 'CHASE', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (4, 'JENNIFER', 'DAVIS', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (5, 'JOHNNY', 'LOLLOBRIGIDA', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (6, 'BETTE', 'NICHOLSON', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (7, 'GRACE', 'MOSTEL', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (8, 'MATTHEW', 'JOHANSSON', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (9, 'JOE', 'SWANK', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (10, 'CHRISTIAN', 'GABLE', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (11, 'ZERO', 'CAGE', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (12, 'KARL', 'BERRY', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (13, 'UMA', 'WOOD', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (14, 'VIVIEN', 'BERGEN', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (15, 'CUBA', 'OLIVIER', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (16, 'FRED', 'COSTNER', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (17, 'HELEN', 'VOIGHT', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (18, 'DAN', 'STREEP', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (19, 'TOM', 'MIRANDA', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (20, 'WHOOPI', 'HURT', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));

INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (1, 'ACADEMY DINOSAUR', 'Un documental sobre un dinosaurio que descubre la academia.', 2006, 1, NULL, 6, 0.99, 86, 20.99, 'PG', 'Deleted Scenes,Behind the Scenes', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (2, 'ACE GOLDFINGER', 'Un agente secreto aficionado al oro enfrenta a un villano elegante.', 2006, 1, NULL, 3, 4.99, 48, 12.99, 'G', 'Trailers,Commentaries', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (3, 'ADAPTATION HOLES', 'Una comedia sobre los huecos que deja la adaptacion de un libro.', 2006, 1, NULL, 7, 2.99, 50, 18.99, 'NC-17', 'Trailers,Deleted Scenes', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (4, 'AFFAIR PREJUDICE', 'Un romance prohibido en una pequena ciudad costera.', 2006, 1, NULL, 5, 2.99, 117, 26.99, 'G', 'Commentaries,Deleted Scenes', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (5, 'AFRICAN EGG', 'Aventura familiar en la sabana africana.', 2006, 1, NULL, 5, 2.99, 100, 26.99, 'G', 'Trailers', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (6, 'AGENT TRUMAN', 'Un espia jubilado regresa para una ultima mision.', 2006, 1, NULL, 3, 0.99, 169, 10.99, 'PG', 'Deleted Scenes', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (7, 'AIRPLANE SIERRA', 'Dos pilotos improvisados intentan aterrizar un avion.', 2006, 1, NULL, 5, 4.99, 98, 19.99, 'PG-13', 'Trailers,Deleted Scenes', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (8, 'AIRPORT POLLOCK', 'Un aeropuerto entra en caos por una tormenta.', 2006, 1, NULL, 6, 4.99, 162, 19.99, 'R', 'Trailers', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (9, 'ALABAMA DEVIL', 'Un músico viaja por el sur de Estados Unidos buscando fama.', 2006, 1, NULL, 3, 0.99, 114, 21.99, 'R', 'Behind the Scenes', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (10, 'ALADDIN CALENDAR', 'Un calendario magico cambia la vida de su dueno.', 2006, 1, NULL, 4, 2.99, 63, 24.99, 'NC-17', 'Trailers,Commentaries', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (11, 'ALAMO VIDEOTAPE', 'Un videotape perdido revela la historia de El Alamo.', 2006, 1, NULL, 5, 0.99, 144, 19.99, 'PG-13', 'Commentaries', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (12, 'ALASKA PHANTOM', 'Un fantasma aparece en un pueblo de Alaska.', 2006, 1, NULL, 6, 0.99, 136, 22.99, 'PG', 'Deleted Scenes', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (13, 'ALI FOREVER', 'Un boxeador retirado vuelve al ring por su familia.', 2006, 1, NULL, 4, 4.99, 90, 22.99, 'R', 'Trailers,Commentaries', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (14, 'ALICE FANTASIA', 'Una nina imagina un mundo lleno de personajes fantásticos.', 2006, 1, NULL, 5, 0.99, 129, 25.99, 'NC-17', 'Trailers', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (15, 'ALIEN CENTER', 'Una estacion espacial recibe una visita inesperada.', 2006, 1, NULL, 3, 4.99, 93, 23.99, 'G', 'Commentaries,Behind the Scenes', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (16, 'ALLEY EVOLUTION', 'Un grupo de amigos transforma un callejon en un centro cultural.', 2006, 1, NULL, 3, 2.99, 109, 22.99, 'NC-17', 'Deleted Scenes', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (17, 'ALONE TRIP', 'Una mochilera recorre Sudamerica sin compania.', 2006, 1, NULL, 4, 0.99, 82, 21.99, 'PG-13', 'Trailers', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (18, 'ALTER VICTORY', 'Un equipo deportivo busca redencion en el campeonato.', 2006, 1, NULL, 6, 2.99, 133, 25.99, 'R', 'Trailers,Deleted Scenes', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (19, 'AMADEUS HOLY', 'Drama sobre un compositor atormentado por su talento.', 2006, 1, NULL, 5, 4.99, 147, 25.99, 'PG-13', 'Commentaries', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (20, 'AMELIE HELLFIGHTERS', 'Comedia romantica con un toque de fantasia.', 2006, 1, NULL, 6, 4.99, 126, 13.99, 'NC-17', 'Trailers', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (21, 'AMERICAN CIRCUS', 'Un circo itinerante llega a un pueblo olvidado.', 2006, 1, NULL, 3, 4.99, 129, 19.99, 'R', 'Deleted Scenes', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (22, 'AMISTAD MIDSUMMER', 'Dos familias unidas por una amistad de verano.', 2006, 1, NULL, 5, 2.99, 154, 22.99, 'PG', 'Trailers,Commentaries', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (23, 'ANACONDA CONFESSIONS', 'Aventura en el amazonas con una serpiente gigante.', 2006, 1, NULL, 6, 2.99, 92, 15.99, 'R', 'Trailers', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (24, 'ANALYZE HOOSIERS', 'Un entrenador de baloncesto analiza a sus rivales.', 2006, 1, NULL, 4, 0.99, 100, 20.99, 'PG-13', 'Behind the Scenes', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));

INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (1, 24, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (2, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (3, 23, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (4, 3, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (4, 8, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (5, 11, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (5, 13, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (5, 18, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (6, 7, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (6, 14, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (6, 20, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (7, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (7, 17, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (7, 22, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (8, 4, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (8, 17, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (9, 7, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (9, 8, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (9, 14, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (9, 20, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (9, 23, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (10, 15, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (10, 22, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (11, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (11, 10, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (12, 19, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (13, 6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (13, 24, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (14, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (14, 4, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (14, 6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (14, 10, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (14, 16, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (15, 9, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (15, 17, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (15, 19, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (16, 3, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (17, 5, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (17, 21, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (18, 8, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (18, 10, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (18, 18, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (19, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (19, 4, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (19, 14, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (19, 22, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (20, 7, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (20, 12, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (20, 15, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (20, 18, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (20, 19, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));

INSERT INTO film_category (film_id, category_id, last_update) VALUES (1, 7, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (1, 11, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (2, 3, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (2, 4, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (3, 5, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (3, 14, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (4, 10, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (4, 11, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (5, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (5, 9, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (6, 9, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (7, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (7, 11, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (8, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (8, 6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (9, 10, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (10, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (10, 4, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (11, 6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (11, 11, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (12, 6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (13, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (13, 3, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (14, 15, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (15, 10, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (16, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (17, 11, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (18, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (18, 14, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (19, 6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (19, 7, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (20, 13, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (20, 14, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (21, 3, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (21, 4, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (22, 6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (22, 14, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (23, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (24, 15, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 200 DAY));

INSERT INTO store (store_id, manager_staff_id, address_id, last_update) VALUES (1, 1, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO store (store_id, manager_staff_id, address_id, last_update) VALUES (2, 2, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));

INSERT INTO staff (staff_id, first_name, last_name, address_id, email, store_id, active, username, password, last_update) VALUES (1, 'Mike', 'Hillyer', 1, 'Mike.Hillyer@sakilastaff.com', 1, TRUE, 'Mike', '8cb2237d0679ca88db6464eac60da96345513964', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));
INSERT INTO staff (staff_id, first_name, last_name, address_id, email, store_id, active, username, password, last_update) VALUES (2, 'Jon', 'Stephens', 3, 'Jon.Stephens@sakilastaff.com', 2, TRUE, 'Jon', '8cb2237d0679ca88db6464eac60da96345513964', DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 300 DAY));

INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (1, 1, 'MARY', 'SMITH', 'mary.smith@sakilacustomer.org', 3, '001-1234567-8', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (2, 1, 'PATRICIA', 'JOHNSON', 'patricia.johnson@sakilacustomer.org', 4, '002-2345678-9', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (3, 1, 'LINDA', 'WILLIAMS', 'linda.williams@sakilacustomer.org', 5, '003-3456789-0', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (4, 1, 'BARBARA', 'JONES', 'barbara.jones@sakilacustomer.org', 6, '004-4567890-1', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (5, 1, 'ELIZABETH', 'BROWN', 'elizabeth.brown@sakilacustomer.org', 7, '005-5678901-2', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (6, 2, 'JENNIFER', 'DAVIS', 'jennifer.davis@sakilacustomer.org', 8, '006-6789012-3', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (7, 2, 'MARIA', 'MILLER', 'maria.miller@sakilacustomer.org', 9, '007-7890123-4', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (8, 2, 'SUSAN', 'WILSON', 'susan.wilson@sakilacustomer.org', 10, '008-8901234-5', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (9, 2, 'MARGARET', 'MOORE', 'margaret.moore@sakilacustomer.org', 11, '009-9012345-6', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (10, 2, 'DOROTHY', 'TAYLOR', 'dorothy.taylor@sakilacustomer.org', 12, '010-0123456-7', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (11, 2, 'LISA', 'ANDERSON', 'lisa.anderson@sakilacustomer.org', 13, '011-1123456-8', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (12, 2, 'NANCY', 'THOMAS', 'nancy.thomas@sakilacustomer.org', 14, '012-2123456-9', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (13, 2, 'KAREN', 'JACKSON', 'karen.jackson@sakilacustomer.org', 15, '013-3123456-0', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (14, 1, 'BETTY', 'WHITE', 'betty.white@sakilacustomer.org', 16, '014-4123456-1', TRUE, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 240 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 60 DAY));

INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (1, 1, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (2, 1, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (3, 1, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (4, 2, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (5, 2, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (6, 3, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (7, 3, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (8, 4, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (9, 4, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (10, 5, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (11, 5, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (12, 6, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (13, 6, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (14, 6, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (15, 7, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (16, 7, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (17, 8, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (18, 9, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (19, 9, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (20, 10, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (21, 10, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (22, 11, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (23, 12, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (24, 12, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (25, 13, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (26, 13, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (27, 13, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (28, 14, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (29, 14, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (30, 15, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (31, 16, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (32, 16, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (33, 17, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (34, 17, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (35, 18, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (36, 19, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (37, 19, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (38, 20, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (39, 20, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (40, 21, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (41, 22, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (42, 23, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (43, 23, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (44, 24, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (45, 24, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 150 DAY));

INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 58 DAY), 4, 6, NULL, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 58 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 41 DAY), 8, 1, NULL, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 41 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (3, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 33 DAY), 12, 9, NULL, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 33 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (4, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 21 DAY), 18, 3, NULL, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 21 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (5, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 14 DAY), 23, 7, NULL, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 14 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 9 DAY), 30, 4, NULL, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 9 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (7, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 5 DAY), 35, 11, NULL, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 5 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (8, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 2 DAY), 40, 5, NULL, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 2 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (9, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 63 DAY), 28, 8, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 62 DAY), 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 63 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (10, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 99 DAY), 7, 11, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 95 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 99 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (11, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 7 DAY), 23, 14, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 2 DAY), 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 7 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (12, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 52 DAY), 25, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 50 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 52 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (13, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 34 DAY), 7, 5, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 29 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 34 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (14, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 34 DAY), 42, 10, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 30 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 34 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (15, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 83 DAY), 16, 6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 79 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 83 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (16, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 68 DAY), 22, 4, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 63 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 68 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (17, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 80 DAY), 5, 6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 76 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 80 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (18, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 18 DAY), 32, 10, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 17 DAY), 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 18 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (19, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 16 DAY), 26, 12, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 14 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 16 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (20, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 61 DAY), 13, 6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 56 DAY), 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 61 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (21, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 89 DAY), 27, 7, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 84 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 89 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (22, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 55 DAY), 36, 7, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 54 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 55 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (23, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 8 DAY), 16, 13, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 3 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 8 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (24, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 69 DAY), 37, 7, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 67 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 69 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (25, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 27 DAY), 37, 7, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 22 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 27 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (26, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 101 DAY), 13, 6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 97 DAY), 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 101 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (27, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 75 DAY), 21, 13, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 73 DAY), 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 75 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (28, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 33 DAY), 20, 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 32 DAY), 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 33 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (29, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 107 DAY), 38, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 105 DAY), 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 107 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (30, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 26 DAY), 7, 14, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 24 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 26 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (31, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 20 DAY), 41, 8, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 16 DAY), 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 20 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (32, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 48 DAY), 43, 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 44 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 48 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (33, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 106 DAY), 44, 6, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 104 DAY), 2, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 106 DAY));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (34, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 65 DAY), 30, 11, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 64 DAY), 1, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 65 DAY));

INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (1, 9, 2, 3, 0.49, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 32 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 32 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (2, 11, 2, 7, 1.50, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 4 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 4 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (3, 8, 2, 9, 0.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 61 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 61 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (4, 11, 1, 10, 2.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 97 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 97 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (5, 14, 2, 11, 0.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 5 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 5 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (6, 2, 1, 12, 4.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 50 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 50 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (7, 5, 1, 13, 2.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 32 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 32 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (8, 10, 1, 14, 2.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 32 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 32 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (9, 6, 1, 15, 4.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 81 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 81 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (10, 4, 1, 16, 0.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 66 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 66 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (11, 6, 1, 17, 4.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 78 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 78 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (12, 10, 2, 18, 2.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 16 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 16 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (13, 12, 1, 19, 4.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 14 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 14 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (14, 6, 2, 20, 0.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 59 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 59 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (15, 7, 1, 21, 4.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 87 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 87 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (16, 7, 1, 22, 4.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 53 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 53 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (17, 13, 1, 23, 4.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 6 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 6 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (18, 7, 1, 24, 4.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 67 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 67 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (19, 7, 1, 25, 4.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 25 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 25 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (20, 6, 2, 26, 0.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 99 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 99 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (21, 13, 2, 27, 2.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 73 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 73 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (22, 2, 2, 28, 2.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 31 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 31 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (23, 1, 2, 29, 4.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 105 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 105 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (24, 14, 1, 30, 2.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 24 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 24 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (25, 8, 2, 31, 2.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 18 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 18 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (26, 1, 1, 32, 2.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 46 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 46 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (27, 6, 2, 33, 0.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 104 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 104 DAY));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (28, 11, 1, 34, 4.99, DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 63 DAY), DATE_SUB(CURRENT_TIMESTAMP, INTERVAL 63 DAY));

SET FOREIGN_KEY_CHECKS=1;
-- Fin de los datos iniciales -----------------------------------
