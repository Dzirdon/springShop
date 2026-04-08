-- Создаем таблицу отзывов, которая связывает Юзера и Продукт
CREATE TABLE reviews (
    id BIGSERIAL PRIMARY KEY,
    comment TEXT NOT NULL,
    rating INTEGER NOT NULL CHECK (rating >= 1 AND rating <= 5),
    user_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    -- Связь с юзером: если юзер удалится, его отзывы тоже (CASCADE)
    CONSTRAINT fk_review_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    -- Связь с продуктом
    CONSTRAINT fk_review_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
);
