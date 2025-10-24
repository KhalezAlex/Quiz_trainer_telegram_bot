CREATE TABLE manager
(
    id bigserial PRIMARY KEY,
    current_view VARCHAR(50),
    state VARCHAR(20) NOT NULL,
    app_user bigint NOT NULL UNIQUE REFERENCES app_user(telegram_user_id) ON DELETE CASCADE
);