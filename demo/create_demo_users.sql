
BEGIN;

CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO auth_users (employee_id, role_id, login, password_hash)
VALUES
    (301, 2, 'anna301',
     crypt('AnnaDemo_301!26', gen_salt('bf', 10))),
    (302, 2, 'maxim302',
     crypt('MaximDemo_302!26', gen_salt('bf', 10))),
    (304, 2, 'dmitry304',
     crypt('DmitryDemo_304!26', gen_salt('bf', 10))),
    (305, 2, 'maria305',
     crypt('MariaDemo_305!26', gen_salt('bf', 10))),
    (306, 2, 'ilya306',
     crypt('IlyaDemo_306!26', gen_salt('bf', 10)))
    ON CONFLICT (employee_id) DO NOTHING;

COMMIT;
