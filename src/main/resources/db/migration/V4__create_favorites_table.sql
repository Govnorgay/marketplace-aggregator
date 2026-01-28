-- ========================================
-- Миграция V4: Создание таблицы favorites
-- Описание: Избранные товары пользователей для отслеживания цен и быстрого доступа
-- Автор: MarketplaceAggregator
-- Дата: 2026-01-28
-- ========================================

CREATE TABLE favorites (
    -- Первичный ключ (автоинкремент)
                           id BIGSERIAL PRIMARY KEY,

    -- Внешний ключ на пользователя
    -- NOT NULL: каждая запись избранного должна быть привязана к пользователю
                           user_id BIGINT NOT NULL,

    -- Внешний ключ на товар
    -- NOT NULL: каждая запись избранного должна быть привязана к товару
                           product_id BIGINT NOT NULL,

    -- Дата и время добавления товара в избранное
    -- Автоматически устанавливается при INSERT
                           added_at TIMESTAMP NOT NULL DEFAULT NOW(),

    -- ========================================
    -- ВНЕШНИЕ КЛЮЧИ
    -- ========================================

    -- Связь Many-to-One с таблицей users
    -- ON DELETE CASCADE: при удалении пользователя удаляются все его избранные товары
                           CONSTRAINT fk_favorites_user
                               FOREIGN KEY (user_id)
                                   REFERENCES users(id)
                                   ON DELETE CASCADE,

    -- Связь Many-to-One с таблицей products
    -- ON DELETE CASCADE: при удалении товара он удаляется из всех избранных
                           CONSTRAINT fk_favorites_product
                               FOREIGN KEY (product_id)
                                   REFERENCES products(id)
                                   ON DELETE CASCADE,

    -- ========================================
    -- УНИКАЛЬНОЕ ОГРАНИЧЕНИЕ
    -- ========================================

    -- Пользователь не может добавить один и тот же товар в избранное дважды
    -- Комбинация (user_id, product_id) должна быть уникальной
                           CONSTRAINT uk_favorites_user_product UNIQUE (user_id, product_id)
);

-- ========================================
-- ИНДЕКСЫ
-- ========================================

-- Индекс для быстрого получения всех избранных товаров пользователя
-- Используется в запросах: SELECT * FROM favorites WHERE user_id = ?
CREATE INDEX idx_favorites_user_id ON favorites(user_id);

-- Индекс для быстрого поиска всех пользователей, добавивших товар в избранное
-- Используется в запросах: SELECT * FROM favorites WHERE product_id = ?
CREATE INDEX idx_favorites_product_id ON favorites(product_id);

-- ========================================
-- КОММЕНТАРИИ
-- ========================================

COMMENT ON TABLE favorites IS 'Избранные товары пользователей для отслеживания цен';
COMMENT ON COLUMN favorites.id IS 'Уникальный идентификатор записи избранного';
COMMENT ON COLUMN favorites.user_id IS 'ID пользователя, который добавил товар в избранное';
COMMENT ON COLUMN favorites.product_id IS 'ID товара, добавленного в избранное';
COMMENT ON COLUMN favorites.added_at IS 'Дата и время добавления товара в избранное';
