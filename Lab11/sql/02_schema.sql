-- Таблиці за моделлю «Відділи — Співробітники — Завдання».
SET NAMES utf8mb4;
-- Назви таблиць і стовпців англійською; відповідність моделі — в коментарях.

DROP TABLE IF EXISTS task;
DROP TABLE IF EXISTS employee;
DROP TABLE IF EXISTS department;

-- Відділи
CREATE TABLE department (
    department_id INT          NOT NULL AUTO_INCREMENT,  -- Номер відділу
    name          CHAR(30)     NOT NULL,                 -- Назва
    phone         CHAR(15),                              -- Телефон (O) — необов'язковий
    PRIMARY KEY (department_id)
);

-- Співробітники
CREATE TABLE employee (
    employee_id   INT          NOT NULL AUTO_INCREMENT,  -- Номер співробітника
    last_name     VARCHAR(20)  NOT NULL,                 -- Прізвище
    first_name    VARCHAR(10)  NOT NULL,                 -- Ім'я
    position      VARCHAR(20),                           -- Посада (O) — необов'язкова
    department_id INT          NOT NULL,                 -- Номер відділу (FK)
    PRIMARY KEY (employee_id),
    CONSTRAINT department_employee_fk                    -- Відділи_Співробітники_FK
        FOREIGN KEY (department_id) REFERENCES department (department_id)
);

-- Завдання
CREATE TABLE task (
    task_id       INT          NOT NULL AUTO_INCREMENT,  -- Номер завдання
    description   VARCHAR(50)  NOT NULL,                 -- Опис завдання
    employee_id   INT          NOT NULL,                 -- Номер співробітника (FK)
    PRIMARY KEY (task_id),
    CONSTRAINT employee_task_fk                          -- Співробітники_Завдання_FK
        FOREIGN KEY (employee_id) REFERENCES employee (employee_id)
);
