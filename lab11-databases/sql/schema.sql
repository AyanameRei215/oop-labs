SET NAMES utf8mb4;
DROP DATABASE IF EXISTS company_db;
CREATE DATABASE company_db CHARACTER SET utf8mb4;
USE company_db;

CREATE TABLE departments (
    id    INTEGER PRIMARY KEY,
    name  CHAR(30) NOT NULL,
    phone CHAR(15)
);

CREATE TABLE employees (
    id            INTEGER PRIMARY KEY,
    last_name     VARCHAR(20) NOT NULL,
    first_name    VARCHAR(10) NOT NULL,
    position      VARCHAR(20),
    department_id INTEGER NOT NULL,
    CONSTRAINT departments_employees_fk
        FOREIGN KEY (department_id) REFERENCES departments (id)
);

CREATE TABLE tasks (
    id          INTEGER PRIMARY KEY AUTO_INCREMENT,
    description VARCHAR(50) NOT NULL,
    employee_id INTEGER NOT NULL,
    CONSTRAINT employees_tasks_fk
        FOREIGN KEY (employee_id) REFERENCES employees (id) ON DELETE CASCADE
);

INSERT INTO departments VALUES
    (1, 'Розробка', '044-111-11-11'),
    (2, 'Тестування', '044-222-22-22'),
    (3, 'Бухгалтерія', NULL);

INSERT INTO employees VALUES
    (1, 'Шевченко', 'Андрій', 'Програміст', 1),
    (2, 'Коваленко', 'Олена', 'Тімлід', 1),
    (3, 'Бондаренко', 'Ігор', 'Тестувальник', 2),
    (4, 'Мельник', 'Ірина', 'Бухгалтер', 3),
    (5, 'Ткаченко', 'Павло', NULL, 2);

INSERT INTO tasks (description, employee_id) VALUES
    ('Спроєктувати базу даних', 1),
    ('Провести code review', 2),
    ('Написати тест-кейси', 3),
    ('Підготувати квартальний звіт', 4),
    ('Виправити помилку авторизації', 1);
