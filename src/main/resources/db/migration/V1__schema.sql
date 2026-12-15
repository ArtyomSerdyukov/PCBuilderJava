CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL UNIQUE,
    slug VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE brands (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL UNIQUE,
    slug VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    category_id BIGINT NOT NULL REFERENCES categories (id),
    brand_id BIGINT NOT NULL REFERENCES brands (id),
    title VARCHAR(255) NOT NULL,
    price NUMERIC(12, 2) NOT NULL DEFAULT 0,
    quantity INTEGER NOT NULL DEFAULT 0,
    description TEXT NOT NULL DEFAULT '',
    image_url VARCHAR(512) NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_products_category ON products (category_id);
CREATE INDEX idx_products_brand ON products (brand_id);
CREATE INDEX idx_products_title_lower ON products (lower(title));

CREATE TABLE processors (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    brand VARCHAR(64) NOT NULL,
    socket VARCHAR(64) NOT NULL,
    chipset_types VARCHAR(255) NOT NULL,
    power_consumption INTEGER NOT NULL DEFAULT 0,
    price NUMERIC(12, 2) NOT NULL DEFAULT 0,
    shop_url VARCHAR(512) NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    image_url VARCHAR(512) NOT NULL DEFAULT ''
);

CREATE TABLE motherboards (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    socket VARCHAR(64) NOT NULL,
    chipset VARCHAR(64) NOT NULL,
    form_factor VARCHAR(64) NOT NULL,
    ram_type VARCHAR(32) NOT NULL,
    price NUMERIC(12, 2) NOT NULL DEFAULT 0,
    shop_url VARCHAR(512) NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    image_url VARCHAR(512) NOT NULL DEFAULT ''
);

CREATE TABLE pc_cases (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    form_factor VARCHAR(64) NOT NULL,
    max_gpu_length INTEGER NOT NULL DEFAULT 0,
    max_cooler_height INTEGER NOT NULL DEFAULT 0,
    price NUMERIC(12, 2) NOT NULL DEFAULT 0,
    shop_url VARCHAR(512) NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    image_url VARCHAR(512) NOT NULL DEFAULT ''
);

CREATE TABLE video_cards (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    power_consumption INTEGER NOT NULL DEFAULT 0,
    length_mm INTEGER NOT NULL DEFAULT 0,
    price NUMERIC(12, 2) NOT NULL DEFAULT 0,
    shop_url VARCHAR(512) NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    image_url VARCHAR(512) NOT NULL DEFAULT ''
);

CREATE TABLE cpu_coolers (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    socket_support VARCHAR(255) NOT NULL,
    height_mm INTEGER NOT NULL DEFAULT 0,
    price NUMERIC(12, 2) NOT NULL DEFAULT 0,
    shop_url VARCHAR(512) NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    image_url VARCHAR(512) NOT NULL DEFAULT ''
);

CREATE TABLE ram_modules (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    ram_type VARCHAR(32) NOT NULL,
    price NUMERIC(12, 2) NOT NULL DEFAULT 0,
    shop_url VARCHAR(512) NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    image_url VARCHAR(512) NOT NULL DEFAULT ''
);

CREATE TABLE storages (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    kind VARCHAR(64) NOT NULL DEFAULT '',
    capacity_gb INTEGER NOT NULL DEFAULT 0,
    price NUMERIC(12, 2) NOT NULL DEFAULT 0,
    shop_url VARCHAR(512) NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    image_url VARCHAR(512) NOT NULL DEFAULT ''
);

CREATE TABLE power_units (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    wattage INTEGER NOT NULL DEFAULT 0,
    price NUMERIC(12, 2) NOT NULL DEFAULT 0,
    shop_url VARCHAR(512) NOT NULL DEFAULT '',
    description TEXT NOT NULL DEFAULT '',
    image_url VARCHAR(512) NOT NULL DEFAULT ''
);

CREATE TABLE cart_items (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products (id) ON DELETE CASCADE,
    quantity INTEGER NOT NULL DEFAULT 1,
    CONSTRAINT uq_cart_user_product UNIQUE (user_id, product_id)
);

CREATE INDEX idx_cart_items_user ON cart_items (user_id);

CREATE TABLE builds (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    total NUMERIC(12, 2) NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_builds_user ON builds (user_id);

CREATE TABLE build_items (
    id BIGSERIAL PRIMARY KEY,
    build_id BIGINT NOT NULL REFERENCES builds (id) ON DELETE CASCADE,
    component_type VARCHAR(32) NOT NULL,
    component_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    price NUMERIC(12, 2) NOT NULL DEFAULT 0,
    image_url VARCHAR(512) NOT NULL DEFAULT ''
);

CREATE INDEX idx_build_items_build ON build_items (build_id);

CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users (id) ON DELETE RESTRICT,
    status VARCHAR(32) NOT NULL DEFAULT 'NEW',
    total NUMERIC(12, 2) NOT NULL DEFAULT 0,
    full_name VARCHAR(255) NOT NULL DEFAULT '',
    phone VARCHAR(64) NOT NULL DEFAULT '',
    address VARCHAR(512) NOT NULL DEFAULT '',
    comment_text TEXT NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_orders_user ON orders (user_id);
CREATE INDEX idx_orders_created_at ON orders (created_at DESC);

CREATE TABLE order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id BIGINT REFERENCES products (id) ON DELETE SET NULL,
    build_id BIGINT REFERENCES builds (id) ON DELETE SET NULL,
    title VARCHAR(255) NOT NULL,
    unit_price NUMERIC(12, 2) NOT NULL DEFAULT 0,
    quantity INTEGER NOT NULL DEFAULT 1
);

CREATE INDEX idx_order_items_order ON order_items (order_id);
