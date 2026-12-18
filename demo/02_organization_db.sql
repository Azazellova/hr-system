-- Демо-данные Organization Service. Выполнять после создания схемы Hibernate.
BEGIN;
TRUNCATE TABLE positions, departments RESTART IDENTITY CASCADE;

INSERT INTO departments (department_id, name, parent_department_id, manager_id)
VALUES
(101, 'Руководство и разработка', NULL, 301),
(102, 'Backend-разработка', 101, 304),
(103, 'Frontend-разработка', 101, 305),
(111, 'HR и администрация', NULL, 303),
(112, 'Подбор персонала', 111, 303);

INSERT INTO positions (position_id, name, department_id)
VALUES
(201, 'Руководитель разработки', 101),
(203, 'Java-разработчик', 102),
(204, 'Frontend-разработчик', 103),
(212, 'HR-специалист', 112),
(215, 'Технический руководитель', 102);

SELECT setval(pg_get_serial_sequence('departments', 'department_id'),
              (SELECT MAX(department_id) FROM departments), TRUE);
SELECT setval(pg_get_serial_sequence('positions', 'position_id'),
              (SELECT MAX(position_id) FROM positions), TRUE);
COMMIT;
