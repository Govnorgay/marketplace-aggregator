-- ========================================
-- Миграция V2: Создание таблицы users
-- Описание: Таблица пользователей для аутентификации и управления избранным
-- Автор: MarketplaceAggregator
-- Дата: 2026-01-28
-- ========================================

CREATE TABLE users (
    -- Первичный ключ (автоинкремент)
                       id BIGSERIAL PRIMARY KEY,

    -- Email пользователя (уникальный, для входа)
    -- Максимальная длина 255 символов (стандарт для email)
                       email VARCHAR(255) NOT NULL UNIQUE,

    -- Хэш пароля (BCrypt)
    -- Пример: "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy"
                       password_hash VARCHAR(255) NOT NULL,

    -- Дата и время регистрации пользователя
    -- Автоматически устанавливается при INSERT
                       registered_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- ========================================
-- ИНДЕКСЫ
-- ========================================

-- Уникальный индекс для быстрого поиска по email
-- Также предотвращает регистрацию двух пользователей с одинаковым email
CREATE UNIQUE INDEX idx_users_email ON users(email);

-- ========================================
-- КОММЕНТАРИИ
-- ========================================

COMMENT ON TABLE users IS 'Пользователи системы для аутентификации и отслеживания цен';
COMMENT ON COLUMN users.id IS 'Уникальный идентификатор пользователя';
COMMENT ON COLUMN users.email IS 'Email пользователя (используется для входа в систему)';
COMMENT ON COLUMN users.password_hash IS 'Хэш пароля, созданный с использованием BCrypt';
COMMENT ON COLUMN users.registered_at IS 'Дата и время регистрации пользователя';