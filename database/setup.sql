-- Schema MotoCare untuk MySQL 8 / MariaDB 10.6 ke atas.
-- Jalankan seluruh isi file ini sekali melalui klien MySQL, Workbench, atau phpMyAdmin.
-- Aplikasi mengisi data contoh secara otomatis ketika semua tabel masih kosong.

CREATE DATABASE IF NOT EXISTS motocare CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE motocare;

-- Person -> Customer
CREATE TABLE IF NOT EXISTS customers (
    id          VARCHAR(20)  NOT NULL,
    name        VARCHAR(255) NOT NULL,
    phone       VARCHAR(16)  NOT NULL,
    active      BOOLEAN      NOT NULL DEFAULT TRUE,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

-- Vehicle -> Motorcycle / Car (single table inheritance, dibedakan kolom type)
CREATE TABLE IF NOT EXISTS vehicles (
    plate_number     VARCHAR(255) NOT NULL,
    customer_id      VARCHAR(20)  NOT NULL,
    type             VARCHAR(10)  NOT NULL,
    brand            VARCHAR(255) NOT NULL,
    model            VARCHAR(255) NOT NULL,
    year             INT          NOT NULL,
    engine_capacity  INT          NULL,
    seat_count       INT          NULL,
    sort_order       INT          NOT NULL,
    PRIMARY KEY (plate_number),
    CONSTRAINT fk_vehicle_customer FOREIGN KEY (customer_id) REFERENCES customers (id),
    CONSTRAINT chk_vehicle_type CHECK (type IN ('MOTOR', 'MOBIL'))
) ENGINE = InnoDB;

-- Person -> Mechanic
CREATE TABLE IF NOT EXISTS mechanics (
    id          VARCHAR(20)  NOT NULL,
    name        VARCHAR(255) NOT NULL,
    phone       VARCHAR(16)  NOT NULL,
    specialty   VARCHAR(255) NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS service_items (
    code         VARCHAR(255) NOT NULL,
    name         VARCHAR(255) NOT NULL,
    description  TEXT         NOT NULL,
    price        BIGINT       NOT NULL,
    sort_order   INT          NOT NULL,
    PRIMARY KEY (code)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS service_orders (
    order_id      VARCHAR(20)  NOT NULL,
    plate_number  VARCHAR(255) NOT NULL,
    mechanic_id   VARCHAR(20)  NULL,
    complaint     TEXT         NOT NULL,
    status        VARCHAR(12)  NOT NULL,
    created_at    DATETIME     NOT NULL,
    PRIMARY KEY (order_id),
    CONSTRAINT fk_order_vehicle FOREIGN KEY (plate_number) REFERENCES vehicles (plate_number),
    CONSTRAINT fk_order_mechanic FOREIGN KEY (mechanic_id) REFERENCES mechanics (id),
    CONSTRAINT chk_order_status CHECK (status IN ('MENUNGGU', 'DIPROSES', 'SELESAI', 'DIBATALKAN'))
) ENGINE = InnoDB;

-- Relasi banyak-ke-banyak ServiceOrder <-> ServiceItem
CREATE TABLE IF NOT EXISTS order_services (
    order_id      VARCHAR(20)  NOT NULL,
    service_code  VARCHAR(255) NOT NULL,
    sort_order    INT          NOT NULL,
    PRIMARY KEY (order_id, service_code),
    CONSTRAINT fk_line_order FOREIGN KEY (order_id) REFERENCES service_orders (order_id),
    CONSTRAINT fk_line_service FOREIGN KEY (service_code) REFERENCES service_items (code)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS invoices (
    invoice_id     VARCHAR(20)  NOT NULL,
    order_id       VARCHAR(20)  NOT NULL,
    customer_name  VARCHAR(255) NOT NULL,
    plate_number   VARCHAR(255) NOT NULL,
    subtotal       BIGINT       NOT NULL,
    discount       BIGINT       NOT NULL,
    total          BIGINT       NOT NULL,
    created_at     DATETIME     NOT NULL,
    PRIMARY KEY (invoice_id),
    UNIQUE KEY uk_invoice_order (order_id),
    CONSTRAINT fk_invoice_order FOREIGN KEY (order_id) REFERENCES service_orders (order_id)
) ENGINE = InnoDB;

-- Salinan rincian layanan saat invoice diterbitkan (tidak ikut berubah bila katalog diedit)
CREATE TABLE IF NOT EXISTS invoice_lines (
    invoice_id    VARCHAR(20)  NOT NULL,
    line_no       INT          NOT NULL,
    service_code  VARCHAR(255) NOT NULL,
    service_name  VARCHAR(255) NOT NULL,
    price         BIGINT       NOT NULL,
    PRIMARY KEY (invoice_id, line_no),
    CONSTRAINT fk_invoice_line FOREIGN KEY (invoice_id) REFERENCES invoices (invoice_id)
) ENGINE = InnoDB;
