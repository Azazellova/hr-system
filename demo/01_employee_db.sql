-- Демо-данные Employee Service. Выполнять только после создания схемы Hibernate.
-- Таблицы employee и worktime принадлежат employee_db.
BEGIN;
TRUNCATE TABLE worktime, employee RESTART IDENTITY CASCADE;

ALTER TABLE employee ALTER COLUMN is_archived SET DEFAULT false;

INSERT INTO employee
(employee_id, last_name, first_name, middle_name, birth_date, phone, email, address,
 department_id, position_id, employment_date, dismissal_date, employment_status,
 work_schedule, is_active)
VALUES
(301, 'Смирнова', 'Анна', 'Игоревна', '1991-04-12', '+79990000001', 'anna.smirnova@example.test',
 'Москва, ул. Лесная, 10', 101, 201, '2024-03-01', NULL, 'ACTIVE', '5/2', TRUE),
(302, 'Орлов', 'Максим', 'Павлович', '1996-08-22', '+79990000002', 'maxim.orlov@example.test',
 'Москва, ул. Новая, 15', 102, 203, '2025-01-15', NULL, 'ACTIVE', '5/2', TRUE),
(303, 'Кузнецова', 'Елена', 'Андреевна', '1993-02-07', '+79990000003', 'elena.kuznetsova@example.test',
 'Москва, ул. Центральная, 7', 112, 212, '2024-09-10', NULL, 'ACTIVE', '5/2', TRUE),
(304, 'Волков', 'Дмитрий', 'Сергеевич', '1988-11-19', '+79990000004', 'dmitry.volkov@example.test',
 'Москва, ул. Садовая, 22', 102, 215, '2023-06-12', NULL, 'ACTIVE', '5/2', TRUE),
(305, 'Петрова', 'Мария', 'Олеговна', '1998-05-30', '+79990000005', 'maria.petrova@example.test',
 'Москва, ул. Полевая, 4', 103, 204, '2025-04-01', NULL, 'ACTIVE', '5/2', TRUE),
(306, 'Соколов', 'Илья', 'Романович', '1994-12-03', '+79990000006', 'ilya.sokolov@example.test',
 'Москва, ул. Парковая, 18', 102, 203, '2022-10-17', NULL, 'ACTIVE', '5/2', TRUE);

SELECT setval(pg_get_serial_sequence('employee', 'employee_id'),
              (SELECT MAX(employee_id) FROM employee), TRUE);

INSERT INTO worktime (employee_id, period, planned_hours, worked_hours, overtime_hours)
VALUES
(301, '2026-11', 160, 160, 0),
(302, '2026-11', 160, 168, 8),
(303, '2026-11', 160, 152, 0),
(304, '2026-11', 160, 172, 12),
(305, '2026-11', 160, 160, 0),
(306, '2026-11', 160, 164, 4);
COMMIT;
