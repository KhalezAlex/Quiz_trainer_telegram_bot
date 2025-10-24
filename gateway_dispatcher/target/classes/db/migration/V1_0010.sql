INSERT INTO app_user
    (telegram_user_id, first_login_date, username, role)
VALUES (292005725, TIMESTAMP '2025-10-04 18:10:50.000000', 'Alexindr', 'admin');

INSERT INTO admin
    (current_view, app_user)
VALUES ('nullable_view', 292005725);