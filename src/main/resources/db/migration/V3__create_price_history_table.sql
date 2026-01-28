-- ========================================
-- Миграция V3: Создание таблицы price_history
-- Описание: История изменения цен товаров для отслеживания динамики и анализа
-- Автор: MarketplaceAggregator
-- Дата: 2026-01-28
-- ========================================

CREATE TABLE price_history (
    -- Первичный ключ (автоинкремент)
                               id BIGSERIAL PRIMARY KEY,

    -- Внешний ключ на товар
    -- NOT NULL: каждая запись истории должна быть привязана к товару
                               product_id BIGINT NOT NULL,

    -- Цена товара в момент записи (в рублях)
    -- NUMERIC(10, 2) = до 99,999,999.99 рублей (8 цифр до запятой, 2 после)
    -- NOT NULL: цена обязательна для записи истории
                               price NUMERIC(10, 2) NOT NULL,

    -- Дата и время фиксации цены
    -- Автоматически устанавливается при INSERT
                               recorded_at TIMESTAMP NOT NULL DEFAULT NOW(),

    -- ========================================
    -- ВНЕШНИЙ КЛЮЧ
    -- ========================================

    -- Связь Many-to-One с таблицей products
    -- ON DELETE CASCADE: при удалении товара удаляются все его записи истории цен
                               CONSTRAINT fk_price_history_product
                                   FOREIGN KEY (product_id)
                                       REFERENCES products(id)
                                       ON DELETE CASCADE
);

-- ========================================
-- ИНДЕКСЫ
-- ========================================

-- Индекс для быстрого поиска всех записей истории цен конкретного товара
-- Используется в запросах: SELECT * FROM price_history WHERE product_id = ?
CREATE INDEX idx_price_history_product_id ON price_history(product_id);

-- Индекс для сортировки по дате записи (DESC для получения последних записей первыми)
-- Используется в запросах: SELECT * FROM price_history WHERE product_id = ? ORDER BY recorded_at DESC
CREATE INDEX idx_price_history_recorded_at ON price_history(recorded_at DESC);

-- ========================================
-- КОММЕНТАРИИ
-- ========================================

COMMENT ON TABLE price_history IS 'История изменения цен товаров на маркетплейсах';
COMMENT ON COLUMN price_history.id IS 'Уникальный идентификатор записи истории цен';
COMMENT ON COLUMN price_history.product_id IS 'ID товара, для которого записана цена';
COMMENT ON COLUMN price_history.price IS 'Цена товара в рублях с точностью до копеек';
COMMENT ON COLUMN price_history.recorded_at IS 'Дата и время фиксации цены (момент парсинга маркетплейса)';
