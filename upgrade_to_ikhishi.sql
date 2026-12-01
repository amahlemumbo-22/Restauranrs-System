USE restaurantdb;

CREATE TABLE IF NOT EXISTS ikhishi_schema_version (
    version_id INT NOT NULL PRIMARY KEY,
    applied_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- This migration is run once by start.ps1. Keep the existing restaurant data.
ALTER TABLE r_company
    ADD COLUMN slug VARCHAR(80) NULL,
    ADD COLUMN company_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    ADD COLUMN created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

UPDATE r_company
SET cname = 'iKhishi Demo Restaurant',
    country = 'South Africa',
    currency = 'ZAR',
    vatcharge = '15',
    slug = CASE WHEN id = 1 THEN 'ikhishi-demo'
                ELSE CONCAT('restaurant-', id) END
WHERE slug IS NULL;

ALTER TABLE r_company
    MODIFY COLUMN slug VARCHAR(80) NOT NULL,
    ADD UNIQUE KEY uq_r_company_slug (slug);

ALTER TABLE r_user
    ADD COLUMN company_id INT NULL,
    ADD COLUMN password_salt VARCHAR(32) NULL,
    ADD COLUMN password_hash VARCHAR(128) NULL,
    ADD KEY ix_r_user_company_role (company_id, roleid),
    ADD CONSTRAINT fk_r_user_company
        FOREIGN KEY (company_id) REFERENCES r_company (id);

UPDATE r_user
SET company_id = 1,
    roleid = 3
WHERE roleid = 2;

INSERT INTO r_user
    (username, email, fname, lname, phone, password, roleid, company_id, groupname)
VALUES
    ('manager', 'manager@ikhishi.local', 'Restaurant', 'Manager', '', 'Manager@123', 2, 1, 'company admin');

ALTER TABLE r_category
    ADD COLUMN company_id INT NOT NULL DEFAULT 1,
    ADD KEY ix_r_category_company (company_id),
    ADD CONSTRAINT fk_r_category_company
        FOREIGN KEY (company_id) REFERENCES r_company (id);

ALTER TABLE r_store
    ADD COLUMN company_id INT NOT NULL DEFAULT 1,
    ADD KEY ix_r_store_company (company_id),
    ADD CONSTRAINT fk_r_store_company
        FOREIGN KEY (company_id) REFERENCES r_company (id);

ALTER TABLE r_table
    ADD COLUMN company_id INT NOT NULL DEFAULT 1,
    ADD KEY ix_r_table_company (company_id),
    ADD CONSTRAINT fk_r_table_company
        FOREIGN KEY (company_id) REFERENCES r_company (id);

ALTER TABLE r_product
    ADD COLUMN company_id INT NOT NULL DEFAULT 1,
    ADD COLUMN stock_quantity INT NOT NULL DEFAULT 100,
    ADD COLUMN stock_unit VARCHAR(30) NOT NULL DEFAULT 'items',
    ADD COLUMN low_stock_threshold INT NOT NULL DEFAULT 10,
    ADD KEY ix_r_product_company (company_id),
    ADD CONSTRAINT fk_r_product_company
        FOREIGN KEY (company_id) REFERENCES r_company (id);

ALTER TABLE r_order
    ADD COLUMN company_id INT NOT NULL DEFAULT 1,
    ADD KEY ix_r_order_company (company_id),
    ADD CONSTRAINT fk_r_order_company
        FOREIGN KEY (company_id) REFERENCES r_company (id);

CREATE TABLE IF NOT EXISTS r_customer_order (
    id BIGINT NOT NULL AUTO_INCREMENT,
    company_id INT NOT NULL,
    customer_id INT NOT NULL,
    order_number VARCHAR(40) NOT NULL,
    subtotal DECIMAL(12,2) NOT NULL,
    vat_amount DECIMAL(12,2) NOT NULL,
    total_amount DECIMAL(12,2) NOT NULL,
    order_status VARCHAR(24) NOT NULL DEFAULT 'PAID_TEST',
    payment_method VARCHAR(24) NOT NULL DEFAULT 'TEST',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_customer_order_number (order_number),
    KEY ix_customer_order_company_time (company_id, created_at),
    KEY ix_customer_order_customer_time (customer_id, created_at),
    CONSTRAINT fk_customer_order_company
        FOREIGN KEY (company_id) REFERENCES r_company (id),
    CONSTRAINT fk_customer_order_customer
        FOREIGN KEY (customer_id) REFERENCES r_user (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS r_customer_order_item (
    id BIGINT NOT NULL AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_id INT NOT NULL,
    product_name VARCHAR(120) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    line_total DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (id),
    KEY ix_customer_order_item_order (order_id),
    CONSTRAINT fk_customer_order_item_order
        FOREIGN KEY (order_id) REFERENCES r_customer_order (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO ikhishi_schema_version (version_id)
VALUES (1)
ON DUPLICATE KEY UPDATE version_id = VALUES(version_id);
