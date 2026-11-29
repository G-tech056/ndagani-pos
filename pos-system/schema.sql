-- Ndagani Agrovet POS: database, tables and sample data
DROP DATABASE IF EXISTS ndagani_pos;
CREATE DATABASE ndagani_pos;
USE ndagani_pos;

CREATE TABLE users (
  user_id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(30) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('CASHIER','SUPERVISOR','ADMIN') NOT NULL
);

CREATE TABLE products (
  product_id INT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(80) NOT NULL,
  category VARCHAR(40) NOT NULL,
  unit_price DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL,
  reorder_level INT NOT NULL
);

CREATE TABLE sales (
  sale_id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  sale_time DATETIME NOT NULL,
  payment_method ENUM('CASH','MPESA') NOT NULL,
  mpesa_code VARCHAR(10),
  total DECIMAL(10,2) NOT NULL,
  FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE sale_items (
  sale_id INT NOT NULL,
  product_id INT NOT NULL,
  quantity INT NOT NULL,
  line_total DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (sale_id, product_id),
  FOREIGN KEY (sale_id) REFERENCES sales(sale_id),
  FOREIGN KEY (product_id) REFERENCES products(product_id)
);

-- Sample products: 16 items in 4 categories
INSERT INTO products (name, category, unit_price, stock, reorder_level) VALUES
('Maize Seed H614 (2 kg)', 'Seeds', 450.00, 60, 15),
('Beans Seed Rosecoco (1 kg)', 'Seeds', 220.00, 80, 20),
('Kale Seed Sukuma Wiki (100 g)', 'Seeds', 150.00, 45, 10),
('Tomato Seed Money Maker (50 g)', 'Seeds', 380.00, 30, 8),
('DAP Fertiliser (50 kg)', 'Fertiliser', 5800.00, 4, 10),
('CAN Fertiliser (50 kg)', 'Fertiliser', 3900.00, 25, 10),
('NPK 17:17:17 (50 kg)', 'Fertiliser', 4600.00, 18, 8),
('Foliar Feed Booster (1 L)', 'Fertiliser', 1250.00, 22, 6),
('Dairy Meal (70 kg)', 'Animal Feeds', 2800.00, 30, 10),
('Layers Mash (70 kg)', 'Animal Feeds', 3200.00, 24, 10),
('Chick Mash (20 kg)', 'Animal Feeds', 1250.00, 40, 12),
('Pig Finisher Meal (70 kg)', 'Animal Feeds', 3000.00, 12, 6),
('Oxytetracycline 20% Injection (100 ml)', 'Veterinary Drugs', 650.00, 35, 10),
('Albendazole Dewormer (500 ml)', 'Veterinary Drugs', 780.00, 20, 8),
('Tick Dip Acaricide (1 L)', 'Veterinary Drugs', 1100.00, 15, 5),
('Poultry Multivitamin (100 g)', 'Veterinary Drugs', 300.00, 5, 8);

INSERT INTO users (username, password_hash, role) VALUES
('cashier', '600000:vchJ4XzEo5hDahO4BrCXyg==:vW4ED2CUA2rCdeZ2rh5wIAqW28GaVib0MTkGoJSm0vQ=', 'CASHIER'),
('supervisor', '600000:2B34lAzEHT4ZcjRsoUOVBA==:tDhS8Jx1mKKEsdb6freEe6zcc1YvKiF54xoaZljPXOQ=', 'SUPERVISOR'),
('admin', '600000:XtkBXIjuaL7fKqlEbQhRtQ==:0c7IdjTEhN2ntfuT4LXhMWRG33MwLlKFf/E4uLJZ32I=', 'ADMIN');

-- Application account: limited rights, this database only
CREATE USER IF NOT EXISTS 'ndagani_app'@'localhost' IDENTIFIED BY '1234MNwk';
GRANT SELECT, INSERT, UPDATE, DELETE ON ndagani_pos.* TO 'ndagani_app'@'localhost';