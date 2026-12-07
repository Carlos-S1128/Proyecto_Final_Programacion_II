-- ---------------------------------------------------------------
-- Base de datos Sakila (version reducida) para el proyecto final
-- Programacion II - INF514
-- ---------------------------------------------------------------
SET REFERENTIAL_INTEGRITY FALSE;
DROP ALL OBJECTS;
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

INSERT INTO country (country_id, country, last_update) VALUES (1, 'Republica Dominicana', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (2, 'Estados Unidos', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (3, 'Espana', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (4, 'Mexico', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (5, 'Colombia', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (6, 'Argentina', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (7, 'Chile', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (8, 'Peru', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (9, 'Canada', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (10, 'Francia', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (11, 'Italia', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (12, 'Brasil', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (13, 'Puerto Rico', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (14, 'Cuba', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (15, 'Venezuela', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (16, 'Ecuador', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (17, 'Uruguay', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (18, 'Panama', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (19, 'Costa Rica', DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO country (country_id, country, last_update) VALUES (20, 'Bolivia', DATEADD('DAY', -400, CURRENT_TIMESTAMP));

INSERT INTO city (city_id, city, country_id, last_update) VALUES (1, 'Santo Domingo', 1, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (2, 'Santiago de los Caballeros', 1, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (3, 'La Romana', 1, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (4, 'San Pedro de Macoris', 1, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (5, 'Puerto Plata', 1, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (6, 'Higuey', 1, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (7, 'New York', 2, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (8, 'Los Angeles', 2, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (9, 'Miami', 2, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (10, 'Madrid', 3, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (11, 'Barcelona', 3, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (12, 'Ciudad de Mexico', 4, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (13, 'Bogota', 5, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (14, 'Medellin', 5, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (15, 'Buenos Aires', 6, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (16, 'Santiago de Chile', 7, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (17, 'Lima', 8, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (18, 'Toronto', 9, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (19, 'Paris', 10, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (20, 'Roma', 11, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (21, 'Sao Paulo', 12, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (22, 'San Juan', 13, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (23, 'La Habana', 14, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (24, 'Caracas', 15, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (25, 'Quito', 16, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (26, 'Montevideo', 17, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (27, 'Ciudad de Panama', 18, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (28, 'San Jose', 19, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (29, 'La Paz', 20, DATEADD('DAY', -400, CURRENT_TIMESTAMP));
INSERT INTO city (city_id, city, country_id, last_update) VALUES (30, 'Valencia', 15, DATEADD('DAY', -400, CURRENT_TIMESTAMP));

INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (1, 'Calle El Conde 45', NULL, 'Zona Colonial', 1, '10201', '809-555-0101', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (2, 'Avenida 27 de Febrero 320', NULL, 'Naco', 1, '10119', '809-555-0102', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (3, 'Calle Duarte 118', NULL, 'Los Prados', 1, '10125', '809-555-0103', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (4, 'Avenida Independencia 77', NULL, 'Gazcue', 1, '10205', '809-555-0104', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (5, 'Calle del Sol 210', NULL, 'Centro', 2, '51000', '829-555-0105', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (6, 'Avenida Estrella Sadhala 15', NULL, 'Los Jardines', 2, '51000', '829-555-0106', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (7, 'Calle Mella 9', NULL, 'Centro', 3, '22000', '809-555-0107', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (8, 'Avenida Francisco Alberto Caamano 88', NULL, 'Villa Caamano', 4, '21000', '809-555-0108', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (9, 'Calle 42 1500', NULL, 'Manhattan', 7, '10036', '212-555-0109', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (10, 'Sunset Boulevard 8800', NULL, 'Hollywood', 8, '90069', '310-555-0110', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (11, 'Brickell Avenue 1200', NULL, 'Brickell', 9, '33131', '305-555-0111', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (12, 'Gran Via 28', NULL, 'Centro', 10, '28013', '915-555-0112', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (13, 'Passeig de Gracia 55', NULL, 'Eixample', 11, '08007', '935-555-0113', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (14, 'Avenida Reforma 222', NULL, 'Cuauhtemoc', 12, '06600', '555-555-0114', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (15, 'Carrera 7 45-60', NULL, 'Chapinero', 13, '11001', '601-555-0115', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (16, 'Avenida Corrientes 1234', NULL, 'San Nicolas', 15, '1043', '115-555-0116', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (17, 'Calle Ahumada 80', NULL, 'Santiago Centro', 16, '8320000', '225-555-0117', DATEADD('DAY', -380, CURRENT_TIMESTAMP));
INSERT INTO address (address_id, address, address2, district, city_id, postal_code, phone, last_update) VALUES (18, 'Avenida Larco 500', NULL, 'Miraflores', 17, '15074', '145-555-0118', DATEADD('DAY', -380, CURRENT_TIMESTAMP));

INSERT INTO language (language_id, name, last_update) VALUES (1, 'English', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO language (language_id, name, last_update) VALUES (2, 'Italian', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO language (language_id, name, last_update) VALUES (3, 'Japanese', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO language (language_id, name, last_update) VALUES (4, 'Mandarin', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO language (language_id, name, last_update) VALUES (5, 'French', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO language (language_id, name, last_update) VALUES (6, 'German', DATEADD('DAY', -350, CURRENT_TIMESTAMP));

INSERT INTO category (category_id, name, last_update) VALUES (1, 'Action', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (2, 'Animation', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (3, 'Children', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (4, 'Classics', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (5, 'Comedy', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (6, 'Documentary', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (7, 'Drama', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (8, 'Family', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (9, 'Foreign', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (10, 'Games', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (11, 'Horror', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (12, 'Music', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (13, 'New', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (14, 'Sci-Fi', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (15, 'Sports', DATEADD('DAY', -350, CURRENT_TIMESTAMP));
INSERT INTO category (category_id, name, last_update) VALUES (16, 'Travel', DATEADD('DAY', -350, CURRENT_TIMESTAMP));

INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (1, 'PENELOPE', 'GUINESS', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (2, 'NICK', 'WAHLBERG', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (3, 'ED', 'CHASE', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (4, 'JENNIFER', 'DAVIS', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (5, 'JOHNNY', 'LOLLOBRIGIDA', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (6, 'BETTE', 'NICHOLSON', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (7, 'GRACE', 'MOSTEL', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (8, 'MATTHEW', 'JOHANSSON', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (9, 'JOE', 'SWANK', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (10, 'CHRISTIAN', 'GABLE', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (11, 'ZERO', 'CAGE', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (12, 'KARL', 'BERRY', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (13, 'UMA', 'WOOD', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (14, 'VIVIEN', 'BERGEN', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (15, 'CUBA', 'OLIVIER', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (16, 'FRED', 'COSTNER', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (17, 'HELEN', 'VOIGHT', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (18, 'DAN', 'STREEP', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (19, 'TOM', 'MIRANDA', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO actor (actor_id, first_name, last_name, last_update) VALUES (20, 'WHOOPI', 'HURT', DATEADD('DAY', -300, CURRENT_TIMESTAMP));

INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (1, 'ACADEMY DINOSAUR', 'Un documental sobre un dinosaurio que descubre la academia.', 2006, 1, NULL, 6, 0.99, 86, 20.99, 'PG', 'Deleted Scenes,Behind the Scenes', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (2, 'ACE GOLDFINGER', 'Un agente secreto aficionado al oro enfrenta a un villano elegante.', 2006, 1, NULL, 3, 4.99, 48, 12.99, 'G', 'Trailers,Commentaries', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (3, 'ADAPTATION HOLES', 'Una comedia sobre los huecos que deja la adaptacion de un libro.', 2006, 1, NULL, 7, 2.99, 50, 18.99, 'NC-17', 'Trailers,Deleted Scenes', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (4, 'AFFAIR PREJUDICE', 'Un romance prohibido en una pequena ciudad costera.', 2006, 1, NULL, 5, 2.99, 117, 26.99, 'G', 'Commentaries,Deleted Scenes', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (5, 'AFRICAN EGG', 'Aventura familiar en la sabana africana.', 2006, 1, NULL, 5, 2.99, 100, 26.99, 'G', 'Trailers', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (6, 'AGENT TRUMAN', 'Un espia jubilado regresa para una ultima mision.', 2006, 1, NULL, 3, 0.99, 169, 10.99, 'PG', 'Deleted Scenes', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (7, 'AIRPLANE SIERRA', 'Dos pilotos improvisados intentan aterrizar un avion.', 2006, 1, NULL, 5, 4.99, 98, 19.99, 'PG-13', 'Trailers,Deleted Scenes', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (8, 'AIRPORT POLLOCK', 'Un aeropuerto entra en caos por una tormenta.', 2006, 1, NULL, 6, 4.99, 162, 19.99, 'R', 'Trailers', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (9, 'ALABAMA DEVIL', 'Un músico viaja por el sur de Estados Unidos buscando fama.', 2006, 1, NULL, 3, 0.99, 114, 21.99, 'R', 'Behind the Scenes', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (10, 'ALADDIN CALENDAR', 'Un calendario magico cambia la vida de su dueno.', 2006, 1, NULL, 4, 2.99, 63, 24.99, 'NC-17', 'Trailers,Commentaries', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (11, 'ALAMO VIDEOTAPE', 'Un videotape perdido revela la historia de El Alamo.', 2006, 1, NULL, 5, 0.99, 144, 19.99, 'PG-13', 'Commentaries', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (12, 'ALASKA PHANTOM', 'Un fantasma aparece en un pueblo de Alaska.', 2006, 1, NULL, 6, 0.99, 136, 22.99, 'PG', 'Deleted Scenes', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (13, 'ALI FOREVER', 'Un boxeador retirado vuelve al ring por su familia.', 2006, 1, NULL, 4, 4.99, 90, 22.99, 'R', 'Trailers,Commentaries', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (14, 'ALICE FANTASIA', 'Una nina imagina un mundo lleno de personajes fantásticos.', 2006, 1, NULL, 5, 0.99, 129, 25.99, 'NC-17', 'Trailers', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (15, 'ALIEN CENTER', 'Una estacion espacial recibe una visita inesperada.', 2006, 1, NULL, 3, 4.99, 93, 23.99, 'G', 'Commentaries,Behind the Scenes', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (16, 'ALLEY EVOLUTION', 'Un grupo de amigos transforma un callejon en un centro cultural.', 2006, 1, NULL, 3, 2.99, 109, 22.99, 'NC-17', 'Deleted Scenes', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (17, 'ALONE TRIP', 'Una mochilera recorre Sudamerica sin compania.', 2006, 1, NULL, 4, 0.99, 82, 21.99, 'PG-13', 'Trailers', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (18, 'ALTER VICTORY', 'Un equipo deportivo busca redencion en el campeonato.', 2006, 1, NULL, 6, 2.99, 133, 25.99, 'R', 'Trailers,Deleted Scenes', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (19, 'AMADEUS HOLY', 'Drama sobre un compositor atormentado por su talento.', 2006, 1, NULL, 5, 4.99, 147, 25.99, 'PG-13', 'Commentaries', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (20, 'AMELIE HELLFIGHTERS', 'Comedia romantica con un toque de fantasia.', 2006, 1, NULL, 6, 4.99, 126, 13.99, 'NC-17', 'Trailers', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (21, 'AMERICAN CIRCUS', 'Un circo itinerante llega a un pueblo olvidado.', 2006, 1, NULL, 3, 4.99, 129, 19.99, 'R', 'Deleted Scenes', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (22, 'AMISTAD MIDSUMMER', 'Dos familias unidas por una amistad de verano.', 2006, 1, NULL, 5, 2.99, 154, 22.99, 'PG', 'Trailers,Commentaries', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (23, 'ANACONDA CONFESSIONS', 'Aventura en el amazonas con una serpiente gigante.', 2006, 1, NULL, 6, 2.99, 92, 15.99, 'R', 'Trailers', DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film (film_id, title, description, release_year, language_id, original_language_id, rental_duration, rental_rate, length, replacement_cost, rating, special_features, last_update) VALUES (24, 'ANALYZE HOOSIERS', 'Un entrenador de baloncesto analiza a sus rivales.', 2006, 1, NULL, 4, 0.99, 100, 20.99, 'PG-13', 'Behind the Scenes', DATEADD('DAY', -200, CURRENT_TIMESTAMP));

INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (2, 9, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (3, 4, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (3, 12, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (3, 22, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (4, 7, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (4, 11, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (4, 22, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (5, 6, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (5, 12, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (5, 19, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (6, 1, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (6, 3, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (6, 7, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (7, 6, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (8, 4, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (8, 14, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (8, 18, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (9, 12, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (10, 19, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (10, 20, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (12, 2, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (12, 10, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (13, 20, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (14, 5, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (14, 20, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (15, 1, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (15, 4, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (15, 9, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (15, 14, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (15, 15, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (15, 21, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (16, 2, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (16, 6, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (16, 9, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (17, 15, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (17, 16, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (18, 3, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (18, 8, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (18, 13, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (18, 24, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (19, 18, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (19, 23, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (20, 1, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (20, 8, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (20, 17, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (20, 18, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_actor (actor_id, film_id, last_update) VALUES (20, 19, DATEADD('DAY', -200, CURRENT_TIMESTAMP));

INSERT INTO film_category (film_id, category_id, last_update) VALUES (1, 4, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (2, 2, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (3, 8, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (3, 15, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (4, 4, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (4, 7, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (5, 16, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (6, 2, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (6, 15, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (7, 11, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (8, 1, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (8, 9, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (9, 7, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (9, 13, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (10, 3, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (10, 6, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (11, 16, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (12, 4, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (12, 12, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (13, 13, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (14, 9, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (15, 6, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (15, 15, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (16, 5, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (17, 1, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (17, 16, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (18, 5, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (18, 9, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (19, 1, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (19, 15, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (20, 7, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (21, 9, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (22, 9, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (22, 14, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (23, 14, DATEADD('DAY', -200, CURRENT_TIMESTAMP));
INSERT INTO film_category (film_id, category_id, last_update) VALUES (24, 1, DATEADD('DAY', -200, CURRENT_TIMESTAMP));

INSERT INTO store (store_id, manager_staff_id, address_id, last_update) VALUES (1, 1, 1, DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO store (store_id, manager_staff_id, address_id, last_update) VALUES (2, 2, 2, DATEADD('DAY', -300, CURRENT_TIMESTAMP));

INSERT INTO staff (staff_id, first_name, last_name, address_id, email, store_id, active, username, password, last_update) VALUES (1, 'Mike', 'Hillyer', 1, 'Mike.Hillyer@sakilastaff.com', 1, TRUE, 'Mike', '8cb2237d0679ca88db6464eac60da96345513964', DATEADD('DAY', -300, CURRENT_TIMESTAMP));
INSERT INTO staff (staff_id, first_name, last_name, address_id, email, store_id, active, username, password, last_update) VALUES (2, 'Jon', 'Stephens', 3, 'Jon.Stephens@sakilastaff.com', 2, TRUE, 'Jon', '8cb2237d0679ca88db6464eac60da96345513964', DATEADD('DAY', -300, CURRENT_TIMESTAMP));

INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (1, 1, 'MARY', 'SMITH', 'mary.smith@sakilacustomer.org', 3, '001-1234567-8', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (2, 1, 'PATRICIA', 'JOHNSON', 'patricia.johnson@sakilacustomer.org', 4, '002-2345678-9', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (3, 1, 'LINDA', 'WILLIAMS', 'linda.williams@sakilacustomer.org', 5, '003-3456789-0', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (4, 1, 'BARBARA', 'JONES', 'barbara.jones@sakilacustomer.org', 6, '004-4567890-1', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (5, 1, 'ELIZABETH', 'BROWN', 'elizabeth.brown@sakilacustomer.org', 7, '005-5678901-2', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (6, 2, 'JENNIFER', 'DAVIS', 'jennifer.davis@sakilacustomer.org', 8, '006-6789012-3', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (7, 2, 'MARIA', 'MILLER', 'maria.miller@sakilacustomer.org', 9, '007-7890123-4', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (8, 2, 'SUSAN', 'WILSON', 'susan.wilson@sakilacustomer.org', 10, '008-8901234-5', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (9, 2, 'MARGARET', 'MOORE', 'margaret.moore@sakilacustomer.org', 11, '009-9012345-6', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (10, 2, 'DOROTHY', 'TAYLOR', 'dorothy.taylor@sakilacustomer.org', 12, '010-0123456-7', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (11, 2, 'LISA', 'ANDERSON', 'lisa.anderson@sakilacustomer.org', 13, '011-1123456-8', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (12, 2, 'NANCY', 'THOMAS', 'nancy.thomas@sakilacustomer.org', 14, '012-2123456-9', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (13, 2, 'KAREN', 'JACKSON', 'karen.jackson@sakilacustomer.org', 15, '013-3123456-0', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));
INSERT INTO customer (customer_id, store_id, first_name, last_name, email, address_id, documento, active, create_date, last_update) VALUES (14, 1, 'BETTY', 'WHITE', 'betty.white@sakilacustomer.org', 16, '014-4123456-1', TRUE, DATEADD('DAY', -240, CURRENT_TIMESTAMP), DATEADD('DAY', -60, CURRENT_TIMESTAMP));

INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (1, 1, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (2, 1, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (3, 1, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (4, 2, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (5, 2, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (6, 3, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (7, 3, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (8, 4, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (9, 4, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (10, 5, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (11, 5, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (12, 6, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (13, 6, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (14, 6, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (15, 7, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (16, 7, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (17, 8, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (18, 9, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (19, 9, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (20, 10, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (21, 10, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (22, 11, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (23, 12, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (24, 12, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (25, 13, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (26, 13, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (27, 13, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (28, 14, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (29, 14, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (30, 15, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (31, 16, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (32, 16, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (33, 17, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (34, 17, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (35, 18, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (36, 19, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (37, 19, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (38, 20, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (39, 20, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (40, 21, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (41, 22, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (42, 23, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (43, 23, 1, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (44, 24, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));
INSERT INTO inventory (inventory_id, film_id, store_id, last_update) VALUES (45, 24, 2, DATEADD('DAY', -150, CURRENT_TIMESTAMP));

INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (1, DATEADD('DAY', -58, CURRENT_TIMESTAMP), 4, 6, NULL, 1, DATEADD('DAY', -58, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (2, DATEADD('DAY', -41, CURRENT_TIMESTAMP), 8, 1, NULL, 2, DATEADD('DAY', -41, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (3, DATEADD('DAY', -33, CURRENT_TIMESTAMP), 12, 9, NULL, 2, DATEADD('DAY', -33, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (4, DATEADD('DAY', -21, CURRENT_TIMESTAMP), 18, 3, NULL, 1, DATEADD('DAY', -21, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (5, DATEADD('DAY', -14, CURRENT_TIMESTAMP), 23, 7, NULL, 2, DATEADD('DAY', -14, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (6, DATEADD('DAY', -9, CURRENT_TIMESTAMP), 30, 4, NULL, 1, DATEADD('DAY', -9, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (7, DATEADD('DAY', -5, CURRENT_TIMESTAMP), 35, 11, NULL, 2, DATEADD('DAY', -5, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (8, DATEADD('DAY', -2, CURRENT_TIMESTAMP), 40, 5, NULL, 1, DATEADD('DAY', -2, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (9, DATEADD('DAY', -49, CURRENT_TIMESTAMP), 29, 12, DATEADD('DAY', -46, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -49, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (10, DATEADD('DAY', -80, CURRENT_TIMESTAMP), 6, 10, DATEADD('DAY', -75, CURRENT_TIMESTAMP), 1, DATEADD('DAY', -80, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (11, DATEADD('DAY', -90, CURRENT_TIMESTAMP), 16, 12, DATEADD('DAY', -87, CURRENT_TIMESTAMP), 1, DATEADD('DAY', -90, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (12, DATEADD('DAY', -87, CURRENT_TIMESTAMP), 29, 13, DATEADD('DAY', -83, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -87, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (13, DATEADD('DAY', -41, CURRENT_TIMESTAMP), 35, 10, DATEADD('DAY', -38, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -41, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (14, DATEADD('DAY', -56, CURRENT_TIMESTAMP), 25, 4, DATEADD('DAY', -55, CURRENT_TIMESTAMP), 1, DATEADD('DAY', -56, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (15, DATEADD('DAY', -53, CURRENT_TIMESTAMP), 36, 10, DATEADD('DAY', -51, CURRENT_TIMESTAMP), 1, DATEADD('DAY', -53, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (16, DATEADD('DAY', -99, CURRENT_TIMESTAMP), 31, 13, DATEADD('DAY', -94, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -99, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (17, DATEADD('DAY', -22, CURRENT_TIMESTAMP), 15, 11, DATEADD('DAY', -17, CURRENT_TIMESTAMP), 1, DATEADD('DAY', -22, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (18, DATEADD('DAY', -80, CURRENT_TIMESTAMP), 23, 2, DATEADD('DAY', -79, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -80, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (19, DATEADD('DAY', -68, CURRENT_TIMESTAMP), 29, 7, DATEADD('DAY', -64, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -68, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (20, DATEADD('DAY', -56, CURRENT_TIMESTAMP), 35, 14, DATEADD('DAY', -51, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -56, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (21, DATEADD('DAY', -14, CURRENT_TIMESTAMP), 20, 12, DATEADD('DAY', -13, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -14, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (22, DATEADD('DAY', -108, CURRENT_TIMESTAMP), 36, 14, DATEADD('DAY', -104, CURRENT_TIMESTAMP), 1, DATEADD('DAY', -108, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (23, DATEADD('DAY', -61, CURRENT_TIMESTAMP), 28, 9, DATEADD('DAY', -56, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -61, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (24, DATEADD('DAY', -83, CURRENT_TIMESTAMP), 21, 13, DATEADD('DAY', -81, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -83, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (25, DATEADD('DAY', -24, CURRENT_TIMESTAMP), 24, 4, DATEADD('DAY', -22, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -24, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (26, DATEADD('DAY', -39, CURRENT_TIMESTAMP), 29, 8, DATEADD('DAY', -36, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -39, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (27, DATEADD('DAY', -52, CURRENT_TIMESTAMP), 27, 6, DATEADD('DAY', -48, CURRENT_TIMESTAMP), 1, DATEADD('DAY', -52, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (28, DATEADD('DAY', -63, CURRENT_TIMESTAMP), 31, 5, DATEADD('DAY', -61, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -63, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (29, DATEADD('DAY', -32, CURRENT_TIMESTAMP), 24, 9, DATEADD('DAY', -27, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -32, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (30, DATEADD('DAY', -70, CURRENT_TIMESTAMP), 21, 11, DATEADD('DAY', -66, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -70, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (31, DATEADD('DAY', -65, CURRENT_TIMESTAMP), 36, 9, DATEADD('DAY', -62, CURRENT_TIMESTAMP), 1, DATEADD('DAY', -65, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (32, DATEADD('DAY', -36, CURRENT_TIMESTAMP), 25, 2, DATEADD('DAY', -31, CURRENT_TIMESTAMP), 1, DATEADD('DAY', -36, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (33, DATEADD('DAY', -53, CURRENT_TIMESTAMP), 38, 6, DATEADD('DAY', -48, CURRENT_TIMESTAMP), 2, DATEADD('DAY', -53, CURRENT_TIMESTAMP));
INSERT INTO rental (rental_id, rental_date, inventory_id, customer_id, return_date, staff_id, last_update) VALUES (34, DATEADD('DAY', -105, CURRENT_TIMESTAMP), 27, 12, DATEADD('DAY', -101, CURRENT_TIMESTAMP), 1, DATEADD('DAY', -105, CURRENT_TIMESTAMP));

INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (1, 9, 2, 3, 0.49, DATEADD('DAY', -32, CURRENT_TIMESTAMP), DATEADD('DAY', -32, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (2, 11, 2, 7, 1.50, DATEADD('DAY', -4, CURRENT_TIMESTAMP), DATEADD('DAY', -4, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (3, 12, 2, 9, 0.99, DATEADD('DAY', -47, CURRENT_TIMESTAMP), DATEADD('DAY', -47, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (4, 10, 1, 10, 2.99, DATEADD('DAY', -78, CURRENT_TIMESTAMP), DATEADD('DAY', -78, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (5, 12, 1, 11, 4.99, DATEADD('DAY', -88, CURRENT_TIMESTAMP), DATEADD('DAY', -88, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (6, 13, 2, 12, 0.99, DATEADD('DAY', -85, CURRENT_TIMESTAMP), DATEADD('DAY', -85, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (7, 10, 2, 13, 2.99, DATEADD('DAY', -39, CURRENT_TIMESTAMP), DATEADD('DAY', -39, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (8, 4, 1, 14, 4.99, DATEADD('DAY', -54, CURRENT_TIMESTAMP), DATEADD('DAY', -54, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (9, 10, 1, 15, 4.99, DATEADD('DAY', -51, CURRENT_TIMESTAMP), DATEADD('DAY', -51, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (10, 13, 2, 16, 2.99, DATEADD('DAY', -97, CURRENT_TIMESTAMP), DATEADD('DAY', -97, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (11, 11, 1, 17, 4.99, DATEADD('DAY', -20, CURRENT_TIMESTAMP), DATEADD('DAY', -20, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (12, 2, 2, 18, 0.99, DATEADD('DAY', -78, CURRENT_TIMESTAMP), DATEADD('DAY', -78, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (13, 7, 2, 19, 0.99, DATEADD('DAY', -66, CURRENT_TIMESTAMP), DATEADD('DAY', -66, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (14, 14, 2, 20, 2.99, DATEADD('DAY', -54, CURRENT_TIMESTAMP), DATEADD('DAY', -54, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (15, 12, 2, 21, 2.99, DATEADD('DAY', -12, CURRENT_TIMESTAMP), DATEADD('DAY', -12, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (16, 14, 1, 22, 4.99, DATEADD('DAY', -106, CURRENT_TIMESTAMP), DATEADD('DAY', -106, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (17, 9, 2, 23, 0.99, DATEADD('DAY', -59, CURRENT_TIMESTAMP), DATEADD('DAY', -59, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (18, 13, 2, 24, 2.99, DATEADD('DAY', -81, CURRENT_TIMESTAMP), DATEADD('DAY', -81, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (19, 4, 2, 25, 0.99, DATEADD('DAY', -22, CURRENT_TIMESTAMP), DATEADD('DAY', -22, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (20, 8, 2, 26, 0.99, DATEADD('DAY', -37, CURRENT_TIMESTAMP), DATEADD('DAY', -37, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (21, 6, 1, 27, 4.99, DATEADD('DAY', -50, CURRENT_TIMESTAMP), DATEADD('DAY', -50, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (22, 5, 2, 28, 2.99, DATEADD('DAY', -61, CURRENT_TIMESTAMP), DATEADD('DAY', -61, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (23, 9, 2, 29, 0.99, DATEADD('DAY', -30, CURRENT_TIMESTAMP), DATEADD('DAY', -30, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (24, 11, 2, 30, 2.99, DATEADD('DAY', -68, CURRENT_TIMESTAMP), DATEADD('DAY', -68, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (25, 9, 1, 31, 4.99, DATEADD('DAY', -63, CURRENT_TIMESTAMP), DATEADD('DAY', -63, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (26, 2, 1, 32, 4.99, DATEADD('DAY', -34, CURRENT_TIMESTAMP), DATEADD('DAY', -34, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (27, 6, 2, 33, 4.99, DATEADD('DAY', -51, CURRENT_TIMESTAMP), DATEADD('DAY', -51, CURRENT_TIMESTAMP));
INSERT INTO payment (payment_id, customer_id, staff_id, rental_id, amount, payment_date, last_update) VALUES (28, 12, 1, 34, 4.99, DATEADD('DAY', -103, CURRENT_TIMESTAMP), DATEADD('DAY', -103, CURRENT_TIMESTAMP));

ALTER TABLE country ALTER COLUMN country_id RESTART WITH 21;
ALTER TABLE city ALTER COLUMN city_id RESTART WITH 31;
ALTER TABLE address ALTER COLUMN address_id RESTART WITH 19;
ALTER TABLE language ALTER COLUMN language_id RESTART WITH 7;
ALTER TABLE category ALTER COLUMN category_id RESTART WITH 17;
ALTER TABLE actor ALTER COLUMN actor_id RESTART WITH 21;
ALTER TABLE film ALTER COLUMN film_id RESTART WITH 25;
ALTER TABLE store ALTER COLUMN store_id RESTART WITH 3;
ALTER TABLE staff ALTER COLUMN staff_id RESTART WITH 3;
ALTER TABLE customer ALTER COLUMN customer_id RESTART WITH 15;
ALTER TABLE inventory ALTER COLUMN inventory_id RESTART WITH 46;
ALTER TABLE rental ALTER COLUMN rental_id RESTART WITH 35;
ALTER TABLE payment ALTER COLUMN payment_id RESTART WITH 29;

SET REFERENTIAL_INTEGRITY TRUE;
-- Fin de los datos iniciales -----------------------------------
