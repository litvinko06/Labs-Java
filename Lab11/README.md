# Лабораторна робота 11 — бази даних (JDBC + MySQL)

## Підготовка бази (MySQL Workbench або консоль mysql, від root)
1. `sql/01_create_database.sql` — база `company_db` (utf8mb4) і користувач `lab_user` / `lab_password`.
2. `sql/02_schema.sql` — таблиці `department`, `employee`, `task` із зовнішніми ключами.
3. `sql/03_data.sql` — тестові дані.

Параметри з'єднання — у `src/main/resources/db.properties`
(інший файл можна передати так: `-Ddb.config=шлях/до/файлу.properties`).

## Запуск
    mvn compile exec:java -Dexec.mainClass=com.company.CompanyMain
або запустити `CompanyMain` з IntelliJ IDEA.

## Тести
    mvn test
Тести працюють із вбудованою базою H2 (режим MySQL), яку створюють ті самі скрипти з папки `sql`,
тому сервер MySQL для них не потрібен.
