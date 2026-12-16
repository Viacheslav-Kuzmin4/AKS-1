-- ============================================================
-- Пекарня: создание и наполнение базы данных
-- ============================================================

DROP TABLE IF EXISTS orders CASCADE;
DROP TABLE IF EXISTS products CASCADE;
DROP TABLE IF EXISTS categories CASCADE;

-- ------------------------------------------------------------
-- Категории продукции
-- ------------------------------------------------------------
CREATE TABLE categories (
    id          SERIAL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500)
);

-- ------------------------------------------------------------
-- Изделия пекарни
-- ------------------------------------------------------------
CREATE TABLE products (
    id           SERIAL PRIMARY KEY,
    name         VARCHAR(150) NOT NULL,
    description  VARCHAR(500),
    price        NUMERIC(10, 2) NOT NULL CHECK (price >= 0),
    weight_grams INT NOT NULL CHECK (weight_grams > 0),
    category_id  INT NOT NULL REFERENCES categories(id) ON DELETE CASCADE
);

-- ------------------------------------------------------------
-- Заказы
-- ------------------------------------------------------------
CREATE TABLE orders (
    id            SERIAL PRIMARY KEY,
    customer_name VARCHAR(200) NOT NULL,
    order_date    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status        VARCHAR(30) NOT NULL DEFAULT 'NEW',
    product_id    INT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    quantity      INT NOT NULL CHECK (quantity > 0),
    total_price   NUMERIC(12, 2) NOT NULL CHECK (total_price >= 0),
    CONSTRAINT chk_status CHECK (status IN ('NEW', 'IN_PROGRESS', 'READY', 'DELIVERED', 'CANCELLED'))
);

-- ------------------------------------------------------------
-- Наполнение: категории
-- ------------------------------------------------------------
INSERT INTO categories (name, description) VALUES
    ('Хлеб',          'Хлебобулочные изделия из разных видов муки'),
    ('Булочки',       'Сдобные и несдобные булочки'),
    ('Пирожные',      'Сладкие пирожные и десерты'),
    ('Пироги',        'Открытые и закрытые пироги');

-- ------------------------------------------------------------
-- Наполнение: изделия
-- ------------------------------------------------------------
INSERT INTO products (name, description, price, weight_grams, category_id) VALUES
    ('Хлеб «Бородинский»',      'Тёмный заварной хлеб с кориандром',        45.00, 500, 1),
    ('Хлеб «Белый»',            'Классический пшеничный хлеб',             40.00, 600, 1),
    ('Батон «Нарезной»',        'Мягкий батон для нарезки',                38.00, 400, 2),
    ('Булочка «С корицей»',     'Сдобная булочка с корицей и сахаром',     35.00, 150, 2),
    ('Круассан',                'Французский слоёный круассан',            55.00, 120, 2),
    ('Пирожное «Наполеон»',     'Слоёное пирожное с заварным кремом',      85.00, 180, 3),
    ('Пирожное «Эклер»',        'Заварное пирожное с шоколадным кремом',   75.00, 130, 3),
    ('Пирог «Яблочный»',        'Открытый пирог с яблоками',               320.00, 900, 4),
    ('Пирог «Вишнёвый»',        'Закрытый пирог с вишнёвой начинкой',      340.00, 950, 4);

-- ------------------------------------------------------------
-- Наполнение: заказы
-- ------------------------------------------------------------
INSERT INTO orders (customer_name, order_date, status, product_id, quantity, total_price) VALUES
    ('Иванов И.И.',   '2026-12-10 09:15:00', 'DELIVERED',  1, 2,  90.00),
    ('Петрова А.С.',  '2026-12-11 10:30:00', 'READY',      5, 4, 220.00),
    ('Сидоров В.В.',  '2026-12-12 12:00:00', 'IN_PROGRESS',8, 1, 320.00),
    ('Кузнецова М.А.','2026-12-13 08:45:00', 'NEW',        6, 3, 255.00),
    ('Орлов Д.Н.',    '2026-12-14 17:20:00', 'CANCELLED',  2, 1,  40.00);