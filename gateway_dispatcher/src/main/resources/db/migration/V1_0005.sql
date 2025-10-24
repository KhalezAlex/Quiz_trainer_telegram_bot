CREATE TABLE trainee
(
    id bigserial PRIMARY KEY,
    name VARCHAR(70),
    current_view VARCHAR(50),
    current_test jsonb,
    app_user bigint NOT NULL UNIQUE REFERENCES app_user(telegram_user_id) ON DELETE CASCADE,
    manager bigint NOT NULL REFERENCES manager(id) ON DELETE CASCADE
);