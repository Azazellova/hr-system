-- Демо-данные HR Service.
-- В hr_db заполняется только hr_requests.
-- Worktime здесь НЕ создаётся: учёт рабочего времени хранится в employee_db.
BEGIN;
TRUNCATE TABLE hr_requests RESTART IDENTITY CASCADE;

INSERT INTO hr_requests
(type, employee_id, department_id, position_id,
 last_name, first_name, middle_name, birth_date, phone, email, address,
 work_schedule, salary, reason, status, start_date, end_date, created_at)
VALUES
('VACATION', 302, NULL, NULL,
 NULL, NULL, NULL, NULL, NULL, NULL, NULL,
 NULL, NULL, 'Ежегодный оплачиваемый отпуск', 'PENDING',
 '2027-01-11', '2027-01-24', TIMESTAMP '2026-12-10 09:30:00'),
('TRANSFER', 305, 102, 203,
 NULL, NULL, NULL, NULL, NULL, NULL, NULL,
 NULL, NULL, 'Перевод из Frontend-разработки в Backend-разработку', 'PENDING',
 NULL, NULL, TIMESTAMP '2026-12-11 11:15:00'),
('SICK_LEAVE', 303, NULL, NULL,
 NULL, NULL, NULL, NULL, NULL, NULL, NULL,
 NULL, NULL, 'Демо-запись больничного листа', 'APPROVED',
 '2026-11-16', '2026-11-20', TIMESTAMP '2026-11-15 08:45:00'),
('INCREASE', 302, NULL, NULL,
 NULL, NULL, NULL, NULL, NULL, NULL, NULL,
 NULL, 155000.00, 'Пересмотр заработной платы по итогам работы', 'PENDING',
 NULL, NULL, TIMESTAMP '2026-12-12 14:00:00'),
('HIRING', NULL, 102, 203,
 'Иванов', 'Алексей', 'Денисович', '1997-06-18', '+79990000007',
 'alexey.ivanov@example.test', 'Москва, ул. Мира, 5',
 '5/2', 140000.00, 'Приём нового Java-разработчика', 'APPROVED',
 NULL, NULL, TIMESTAMP '2026-12-01 10:00:00');
COMMIT;
