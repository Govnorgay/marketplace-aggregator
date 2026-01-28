-- ========================================
-- Миграция V1: Создание таблицы products
-- Описание: Основная таблица для хранения товаров с маркетплейсов (Ozon, Wildberries)
-- Автор: MarketplaceAggregator
-- Дата: 2026-01-28
-- ========================================
CREATE TYPE marketplace_enum AS ENUM ('OZON', 'WILDBERRIES', 'YANDEX_MARKET');

-- Создание таблицы products
CREATE TABLE products (
    -- Первичный ключ (автоинкремент через SERIAL = BIGINT + SEQUENCE)
                          id BIGSERIAL PRIMARY KEY,

    -- Название товара (обязательное поле, максимум 500 символов)
                          name VARCHAR(500) NOT NULL,

    -- ID товара на маркетплейсе (обязательное поле)
                          external_id VARCHAR(255) NOT NULL,

    -- Название маркетплейса (используем enum для строгой типизации)
                          marketplace marketplace_enum NOT NULL,

    -- URL страницы товара на маркетплейсе (обязательное поле)
                          url TEXT NOT NULL,

    -- URL изображения товара (опционально)
                          image_url TEXT,

    -- Дата и время создания записи (автоматически заполняется при INSERT)
                          created_at TIMESTAMP NOT NULL DEFAULT NOW(),

    -- Дата и время последнего обновления записи (автоматически обновляется при UPDATE)
                          updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ========================================
-- ИНДЕКСЫ для оптимизации производительности
-- ========================================

-- Уникальный индекс для предотвращения дублирования товаров
-- Комбинация (marketplace + external_id) должна быть уникальной
-- Например: не может быть двух товаров с (OZON, "123456")
CREATE UNIQUE INDEX idx_products_marketplace_external_id
    ON products(marketplace, external_id);

-- Индекс для быстрого поиска по маркетплейсу
-- Используется в запросах типа: SELECT * FROM products WHERE marketplace = 'OZON'
CREATE INDEX idx_products_marketplace
    ON products(marketplace);

-- Индекс для быстрого поиска по названию (для полнотекстового поиска)
-- Используется в запросах типа: SELECT * FROM products WHERE name ILIKE '%iPhone%'
CREATE INDEX idx_products_name
    ON products USING gin(to_tsvector('russian', name));

-- Индекс для сортировки по дате создания (для пагинации)
CREATE INDEX idx_products_created_at
    ON products(created_at DESC);

-- ========================================
-- КОММЕНТАРИИ к таблице и колонкам (для документации)
-- ========================================

COMMENT ON TABLE products IS 'Таблица товаров, спарсенных с маркетплейсов (Ozon, Wildberries, Яндекс.Маркет)';

COMMENT ON COLUMN products.id IS 'Уникальный идентификатор товара (автоинкремент)';
COMMENT ON COLUMN products.name IS 'Название товара с маркетплейса';
COMMENT ON COLUMN products.external_id IS 'ID товара на маркетплейсе (например, артикул Ozon)';
COMMENT ON COLUMN products.marketplace IS 'Название маркетплейса (OZON, WILDBERRIES, YANDEX_MARKET)';
COMMENT ON COLUMN products.url IS 'Прямая ссылка на страницу товара';
COMMENT ON COLUMN products.image_url IS 'Ссылка на основное изображение товара';
COMMENT ON COLUMN products.created_at IS 'Дата и время первого добавления товара в БД';
COMMENT ON COLUMN products.updated_at IS 'Дата и время последнего обновления информации о товаре';
