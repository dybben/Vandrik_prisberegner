-- Vandrik database script
DROP DATABASE IF EXISTS vandrik;
CREATE DATABASE vandrik CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE vandrik;

-- ADDRESSES
CREATE TABLE addresses (
  address_id INT AUTO_INCREMENT PRIMARY KEY,
  street VARCHAR(200),
  street_number VARCHAR(50),
  postal_code VARCHAR(20),
  city VARCHAR(100),
  country VARCHAR(100)
) ENGINE=InnoDB;

-- DEALERS
CREATE TABLE dealers (
  dealer_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(150) NOT NULL,
  contact_name VARCHAR(150),
  email VARCHAR(255),
  address_id INT,
  phone VARCHAR(50),
  CONSTRAINT fk_dealer_address FOREIGN KEY (address_id) REFERENCES addresses(address_id) ON DELETE SET NULL
) ENGINE=InnoDB;

-- PRODUCTS
CREATE TABLE products (
  product_id INT AUTO_INCREMENT PRIMARY KEY,
  product_name VARCHAR(150) NOT NULL,
  description TEXT
) ENGINE=InnoDB;

-- SIZES
CREATE TABLE sizes (
  size_id INT AUTO_INCREMENT PRIMARY KEY,
  label VARCHAR(50) NOT NULL,       -- e.g. "0.5 L"
  volume_l DECIMAL(4,2) NOT NULL    -- volume in liters, fx 0.50, 1.00
) ENGINE=InnoDB;

-- PRODUCT_VARIANTS (product + size)
CREATE TABLE product_variants (
  variant_id INT AUTO_INCREMENT PRIMARY KEY,
  product_id INT NOT NULL,
  size_id INT NOT NULL,
  sku VARCHAR(100),
  CONSTRAINT fk_variant_product FOREIGN KEY (product_id) REFERENCES products(product_id) ON DELETE CASCADE,
  CONSTRAINT fk_variant_size FOREIGN KEY (size_id) REFERENCES sizes(size_id) ON DELETE RESTRICT,
  UNIQUE KEY ux_product_size (product_id, size_id)
) ENGINE=InnoDB;

-- PRICES
CREATE TABLE prices (
  price_id INT AUTO_INCREMENT PRIMARY KEY,
  variant_id INT NOT NULL,
  dk_dealer_price DECIMAL(10,2),
  eu_b2b_price DECIMAL(10,2),
  currency VARCHAR(10) DEFAULT 'DKK',
  valid_from DATE DEFAULT (CURRENT_DATE),
  CONSTRAINT fk_price_variant FOREIGN KEY (variant_id) REFERENCES product_variants(variant_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- STOCK
CREATE TABLE stock (
  stock_id INT AUTO_INCREMENT PRIMARY KEY,
  variant_id INT NOT NULL,
  total_qty INT DEFAULT 0,
  sent_dk INT DEFAULT 0,
  sent_eu INT DEFAULT 0,
  remainder INT GENERATED ALWAYS AS (total_qty - sent_dk - sent_eu) STORED,
  last_updated DATE,
  CONSTRAINT fk_stock_variant FOREIGN KEY (variant_id) REFERENCES product_variants(variant_id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- B2B_REQUESTS
CREATE TABLE b2b_requests (
  request_id INT AUTO_INCREMENT PRIMARY KEY,
  dealer_id INT NOT NULL,
  variant_id INT NOT NULL,
  quantity INT NOT NULL,
  requested_at DATETIME DEFAULT CURRENT_TIMESTAMP,
  status ENUM('new','processing','confirmed','rejected') DEFAULT 'new',
  note TEXT,
  CONSTRAINT fk_request_dealer FOREIGN KEY (dealer_id) REFERENCES dealers(dealer_id) ON DELETE CASCADE,
  CONSTRAINT fk_request_variant FOREIGN KEY (variant_id) REFERENCES product_variants(variant_id) ON DELETE RESTRICT
) ENGINE=InnoDB;


-- ----------------------------
-- Indsæt eksempeldata (addresses + dealers)
-- ----------------------------

INSERT INTO addresses (street, street_number, postal_code, city, country) VALUES
('Friedrichstrasse','45','10115','Berlin','Germany'),
('Østerbrogade','120','2100','Copenhagen','Denmark'),
('Alexanderplatz','3','10117','Berlin','Germany'),
('Amagerbrogade','250','8000','Aarhus','Denmark'),
('Vesterbrogade','15','7100','Vejle','Denmark');

INSERT INTO dealers (name, contact_name, email, address_id) VALUES
('GlobalWaters','Klara Meier','klara.meier@globalwaters.de', 1),
('AquaWorld','Jonas Mikkelsen','jonas.mikkelsen@aquaworld.dk', 2),
('HydroFresh','Lars Becker','lars.becker@hydrofresh.de', 3),
('Watter A','SoYie Lund','soYie.lund@hydrofresh.dk', 4),
('WatersIN','Henrik Thomsen','henrik.thomsen@globalwaters.dk', 5);

-- ----------------------------
-- Produkter og størrelser
-- ----------------------------
INSERT INTO products (product_name, description) VALUES
('Vandrik', 'Dansk mineralvand');

INSERT INTO sizes (label, volume_l) VALUES
('0.25 L', 0.25),
('0.5 L', 0.50),
('1.0 L', 1.00);

-- Opret variant-kombinationer (Vandrik x størrelser)
INSERT INTO product_variants (product_id, size_id, sku) VALUES
(1, 1, 'VANDRIK-025'),
(1, 2, 'VANDRIK-050'),
(1, 3, 'VANDRIK-100');

-- ----------------------------
-- Priser (fra sample)
-- ----------------------------
-- antager variant_id: 1 -> 0.25L, 2 -> 0.5L, 3 -> 1.0L
INSERT INTO prices (variant_id, dk_dealer_price, eu_b2b_price, currency, valid_from) VALUES
(1, 3.00, 2.50, 'DKK', '2025-01-01'),
(2, 5.00, 4.20, 'DKK', '2025-01-01'),
(3, 8.00, 6.80, 'DKK', '2025-01-01');

-- ----------------------------
-- Stock (fra sample produktlager)
-- ----------------------------
INSERT INTO stock (variant_id, total_qty, sent_dk, sent_eu, last_updated) VALUES
(3, 8000, 3000, 2500, '2025-11-03'),  -- Big 1.0 L
(2, 9400, 4200, 2800, '2025-11-03'),  -- Medium 0.5 L
(1, 15000, 6000, 5000, '2025-11-03'); -- Mini 0.25 L

-- ----------------------------
-- B2B-forespørgsler (eksempel)
-- For at linke til varianter skal vi kende variant_id:
-- variant_id 3 = 1.0 L, 2 = 0.5L, 1 = 0.25L
-- Mapper eksempelrækker til forhandlere:
INSERT INTO b2b_requests (dealer_id, variant_id, quantity, requested_at, status, note) VALUES
(1, 2, 50, '2025-11-10 10:00:00', 'ny', 'Bestilling fra GlobalWaters - 0.5L'),
(2, 3, 100, '2025-11-11 09:30:00', 'ny', 'Bestilling fra AquaWorld - 1.0L'),
(3, 3, 40, '2025-11-12 14:15:00', 'behandles', 'HydroFresh - 1.0L'),
(4, 1, 200, '2025-11-13 08:00:00', 'bekræftet', 'Watter A - 0.25L'),
(5, 3, 75, '2025-11-14 11:00:00', 'ny', 'WatersIN - 1.0L');
