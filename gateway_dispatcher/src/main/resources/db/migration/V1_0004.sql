CREATE TABLE admin
(
    id bigserial PRIMARY KEY,
    current_view VARCHAR(50),
    app_user bigint NOT NULL UNIQUE REFERENCES app_user(telegram_user_id) ON DELETE CASCADE
);