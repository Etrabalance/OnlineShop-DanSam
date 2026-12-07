-- Создаёт таблицы или дополняет схему из internet-shop-postgresql.
-- Данные не удаляются. Скрипт также выполняется программой при запуске.
CREATE TABLE IF NOT EXISTS categories (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);
CREATE TABLE IF NOT EXISTS products (
    id SERIAL PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    price NUMERIC(10,2) NOT NULL CHECK(price >= 0),
    stock INTEGER NOT NULL DEFAULT 0 CHECK(stock >= 0),
    category_id INTEGER NOT NULL REFERENCES categories(id)
);
CREATE TABLE IF NOT EXISTS customers (
    id SERIAL PRIMARY KEY,
    name VARCHAR(100),
    email VARCHAR(150) UNIQUE,
    username VARCHAR(100) NOT NULL UNIQUE,
    password_hash TEXT NOT NULL,
    balance NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK(balance >= 0)
);
-- Старые покупатели без аккаунта остаются в базе; для входа регистрируется новый аккаунт.
ALTER TABLE customers ADD COLUMN IF NOT EXISTS username VARCHAR(100) UNIQUE;
ALTER TABLE customers ADD COLUMN IF NOT EXISTS password_hash TEXT;
ALTER TABLE customers ADD COLUMN IF NOT EXISTS balance NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK(balance >= 0);
ALTER TABLE customers ADD COLUMN IF NOT EXISTS role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER' CHECK (role IN ('CUSTOMER', 'ADMIN'));
ALTER TABLE customers ALTER COLUMN name DROP NOT NULL;
ALTER TABLE customers ALTER COLUMN email DROP NOT NULL;
INSERT INTO customers(username, password_hash, balance, role) VALUES ('admin', 'admin', 0, 'ADMIN') ON CONFLICT(username) DO NOTHING;
CREATE TABLE IF NOT EXISTS orders (
    id SERIAL PRIMARY KEY,
    customer_id INTEGER NOT NULL REFERENCES customers(id),
    order_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL,
    total_amount NUMERIC(10,2) NOT NULL CHECK(total_amount >= 0)
);
CREATE TABLE IF NOT EXISTS order_items (
    id SERIAL PRIMARY KEY,
    order_id INTEGER NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
    product_id INTEGER NOT NULL REFERENCES products(id),
    quantity INTEGER NOT NULL CHECK(quantity > 0),
    price NUMERIC(10,2) NOT NULL CHECK(price >= 0),
    product_name VARCHAR(150) NOT NULL,
    UNIQUE(order_id, product_id)
);
ALTER TABLE order_items ADD COLUMN IF NOT EXISTS product_name VARCHAR(150);
UPDATE order_items oi SET product_name=p.name FROM products p
WHERE oi.product_id=p.id AND oi.product_name IS NULL;
ALTER TABLE order_items ALTER COLUMN product_name SET NOT NULL;

-- Расширенный демонстрационный каталог (60 товаров в 10 категориях).
-- Можно запускать повторно: категории и товары-дубликаты не добавляются.
INSERT INTO categories(name) VALUES
('Смартфоны'), ('Ноутбуки'), ('Компьютеры и комплектующие'), ('Телевизоры и аудио'),
('Фото и видео'), ('Бытовая техника'), ('Дом и кухня'), ('Игры и консоли'),
('Аксессуары'), ('Сеть и хранение')
ON CONFLICT(name) DO NOTHING;

INSERT INTO products(name, price, stock, category_id)
SELECT v.name, v.price, v.stock, c.id
FROM (VALUES
('Смартфон Nova X 128 ГБ', 189990.00, 18, 'Смартфоны'),
('Смартфон Nova X Pro 256 ГБ', 279990.00, 12, 'Смартфоны'),
('Смартфон Pixelia 8 128 ГБ', 229990.00, 9, 'Смартфоны'),
('Смартфон Pixelia 8 Pro 256 ГБ', 329990.00, 6, 'Смартфоны'),
('Смартфон Galaxy A55 128 ГБ', 169990.00, 22, 'Смартфоны'),
('Смартфон Galaxy S24 256 ГБ', 399990.00, 7, 'Смартфоны'),
('Смартфон Redmi Note 13 256 ГБ', 119990.00, 25, 'Смартфоны'),
('Смартфон Redmi Note 13 Pro 512 ГБ', 159990.00, 14, 'Смартфоны'),
('Смартфон iPhone 15 128 ГБ', 379990.00, 8, 'Смартфоны'),
('Смартфон iPhone 15 Pro 256 ГБ', 529990.00, 4, 'Смартфоны'),
('Ноутбук AirBook 13 i5 512 ГБ', 429990.00, 8, 'Ноутбуки'),
('Ноутбук AirBook 15 i7 1 ТБ', 589990.00, 5, 'Ноутбуки'),
('Ноутбук ThinkPro 14 Ryzen 5', 399990.00, 11, 'Ноутбуки'),
('Ноутбук ThinkPro 16 Ryzen 7', 579990.00, 6, 'Ноутбуки'),
('Ноутбук GameForce 15 RTX 4050', 649990.00, 7, 'Ноутбуки'),
('Ноутбук GameForce 17 RTX 4060', 829990.00, 3, 'Ноутбуки'),
('Ультрабук ZenLite 14 16 ГБ', 499990.00, 9, 'Ноутбуки'),
('Ноутбук StudioBook 16 OLED', 899990.00, 2, 'Ноутбуки'),
('Хромбук EduBook 14', 179990.00, 15, 'Ноутбуки'),
('Ноутбук WorkMate 15 8 ГБ', 289990.00, 13, 'Ноутбуки'),
('Процессор Ryzen 5 7600', 119990.00, 12, 'Компьютеры и комплектующие'),
('Процессор Core i5-14400F', 139990.00, 10, 'Компьютеры и комплектующие'),
('Видеокарта GeForce RTX 4060 8 ГБ', 249990.00, 7, 'Компьютеры и комплектующие'),
('Видеокарта GeForce RTX 4070 Super', 429990.00, 4, 'Компьютеры и комплектующие'),
('Материнская плата B650 WiFi', 119990.00, 8, 'Компьютеры и комплектующие'),
('Оперативная память DDR5 32 ГБ', 45990.00, 20, 'Компьютеры и комплектующие'),
('SSD NVMe 1 ТБ', 39990.00, 30, 'Компьютеры и комплектующие'),
('SSD NVMe 2 ТБ', 69990.00, 16, 'Компьютеры и комплектующие'),
('Монитор 27 дюймов QHD 165 Гц', 159990.00, 9, 'Компьютеры и комплектующие'),
('Игровой ПК Ryzen 7 RTX 4070', 1099990.00, 2, 'Компьютеры и комплектующие'),
('Телевизор 43 дюйма 4K Smart', 229990.00, 8, 'Телевизоры и аудио'),
('Телевизор 55 дюймов QLED', 429990.00, 5, 'Телевизоры и аудио'),
('Телевизор 65 дюймов OLED', 899990.00, 2, 'Телевизоры и аудио'),
('Саундбар Cinema 2.1', 139990.00, 7, 'Телевизоры и аудио'),
('Портативная колонка Boom Mini', 39990.00, 18, 'Телевизоры и аудио'),
('Наушники беспроводные Studio', 89990.00, 14, 'Телевизоры и аудио'),
('Наушники с шумоподавлением Pro', 149990.00, 9, 'Телевизоры и аудио'),
('Умная колонка Voice Home', 49990.00, 20, 'Телевизоры и аудио'),
('Виниловый проигрыватель Classic', 119990.00, 4, 'Телевизоры и аудио'),
('Микрофон USB Stream', 59990.00, 11, 'Телевизоры и аудио'),
('Фотоаппарат Mirror X 24 Мп', 599990.00, 3, 'Фото и видео'),
('Фотоаппарат Mirror X 45 Мп', 899990.00, 2, 'Фото и видео'),
('Объектив 35 мм f/1.8', 189990.00, 5, 'Фото и видео'),
('Объектив 50 мм f/1.4', 279990.00, 3, 'Фото и видео'),
('Экшн-камера Action 4K', 179990.00, 8, 'Фото и видео'),
('Стабилизатор для смартфона', 79990.00, 9, 'Фото и видео'),
('Штатив алюминиевый 160 см', 29990.00, 14, 'Фото и видео'),
('Карта памяти SDXC 256 ГБ', 24990.00, 25, 'Фото и видео'),
('Кольцевая лампа с держателем', 19990.00, 17, 'Фото и видео'),
('Видеокамера HomeCam 2K', 89990.00, 6, 'Фото и видео'),
('Пылесос робот CleanBot', 199990.00, 7, 'Бытовая техника'),
('Пылесос вертикальный Cyclone', 129990.00, 10, 'Бытовая техника'),
('Кофемашина Barista Compact', 249990.00, 4, 'Бытовая техника'),
('Мультиварка Chef 5 л', 49990.00, 12, 'Бытовая техника'),
('Блендер ProMix 1000 Вт', 39990.00, 13, 'Бытовая техника'),
('Электрочайник Steel 1.7 л', 19990.00, 18, 'Бытовая техника'),
('Очиститель воздуха PureAir', 89990.00, 6, 'Бытовая техника'),
('Увлажнитель воздуха Aqua 4 л', 34990.00, 11, 'Бытовая техника'),
('Микроволновая печь 20 л', 59990.00, 8, 'Бытовая техника'),
('Холодильник двухкамерный 350 л', 399990.00, 3, 'Бытовая техника')
) AS v(name, price, stock, category)
JOIN categories c ON c.name = v.category
WHERE NOT EXISTS (SELECT 1 FROM products p WHERE p.name = v.name);
