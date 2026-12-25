# Демо-данные для микросервисной версии HR System

Старый `demo_seed.sql` был рассчитан на монолитную БД: он вставлял сотрудников,
подразделения и должности в одну базу. В текущей версии у каждого сервиса своя БД,
поэтому данные разделены на отдельные SQL-файлы.

## Что добавлено

| Файл | База данных | Что создаёт |
|---|---|---|
| `01_employee_db.sql` | `employee_db` | 5 сотрудников и примеры рабочего времени |
| `02_organization_db.sql` | `organization_db` | 5 подразделений и 5 должностей |
| `03_hr_db.sql` | `hr_db` | рабочее время и 3 кадровые заявки |
| `04_document_db.sql` | `document_db` | 3 демонстрационных документа |

`auth_db` отдельно не заполняется SQL-скриптом: пароли должны храниться в виде BCrypt-хеша.
Первоначальная учётная запись HR создаётся приложением `Auth Service` из переменных `.env`.

Все записи используют ID сотрудников 301–305. Сначала загрузите данные в Employee DB,
затем Organization DB, HR DB и Document DB. Внешние ID между базами — это обычные
числовые идентификаторы, а не межбазовые внешние ключи.

## Порядок загрузки через PowerShell

Запустите из корня проекта базы:

```powershell
docker compose up -d employee-db organization-db hr-db document-db auth-db
```

Дождитесь готовности:

```powershell
docker compose ps
```

Загрузите каждый файл в соответствующий контейнер:

```powershell
Get-Content -Raw .\demo\01_employee_db.sql | docker compose exec -T employee-db psql -U postgres -d employee_db
Get-Content -Raw .\demo\02_organization_db.sql | docker compose exec -T organization-db psql -U postgres -d organization_db
Get-Content -Raw .\demo\03_hr_db.sql | docker compose exec -T hr-db psql -U postgres -d hr_db
Get-Content -Raw .\demo\04_document_db.sql | docker compose exec -T document-db psql -U postgres -d document_db
```

Если в `.env` пользователь PostgreSQL отличается от `postgres`, замените `-U postgres`
на значение `POSTGRES_USER`. Команды рассчитаны на стандартные имена контейнеров из
этого `docker-compose.yml`.

Альтернативно можно открыть соответствующую БД в pgAdmin / IntelliJ Database и выполнить
SQL-файл именно в ней. Не запускайте все четыре файла в одной базе.

## Учётная запись HR и вход

В проекте предусмотрено автоматическое создание одной начальной учётной записи HR.
В `.env` (создаётся копированием `.env.example`) задайте:

```dotenv
BOOTSTRAP_HR_EMPLOYEE_ID=303
BOOTSTRAP_HR_ROLE_ID=1
BOOTSTRAP_HR_LOGIN=hr
BOOTSTRAP_HR_PASSWORD=ChangeMe_HR_2026!
```

Это демонстрационный пароль-пример. Для реального использования замените его на свой
длинный пароль (не менее 12 символов). Важно: сотрудник с ID `303` должен существовать
в `employee_db`, поэтому сначала загрузите `01_employee_db.sql`.

Также заполните обязательные секреты из `.env.example`:
- `POSTGRES_PASSWORD` — пароль PostgreSQL;
- `AUTH_INTERNAL_SECRET` — общий секрет внутренних запросов;
- `TEMP_PASSWORD_SECRET_KEY` — Base64-ключ AES длиной 32 байта после декодирования;
- `COMPANY_NAME` — название организации.

После этого запускайте весь стек:

```powershell
docker compose up -d --build
```

Откройте сайт через API Gateway: `http://localhost:8080`.

Если Auth Service уже запускался раньше с пустыми bootstrap-переменными, после их добавления
перезапустите его:

```powershell
docker compose up -d --build auth-service
docker compose logs --tail 100 auth-service
```

Если пользователь `employee_id=303` уже существует в `auth_db`, initializer его не
перезаписывает. Если нужно изменить пароль существующей учётной записи, используйте
предусмотренный в приложении механизм смены/сброса пароля либо очистите только тестовую
БД `auth_db` после резервного копирования.

## Важное про «администратора»

В текущем исходном коде `RoleConstants` определяет только две роли:
- `1` — `HR`;
- `2` — `EMPLOYEE`.

Отдельной роли `ADMIN` и отдельного администратора bootstrap-механизм не создаёт.
Поэтому для демонстрации с полными правами используйте HR-учётную запись `hr`.
Если под «админом» нужна именно отдельная учётная запись с ролью `ADMIN`, потребуется
добавить эту роль в модель авторизации и правила доступа; нельзя корректно получить её
простым добавлением строки в SQL. Пока не используйте логин `admin` как будто такая роль
уже реализована.

## Проверка демо-данных

После запуска сервисов можно проверить:
- Employee Service Swagger: `http://localhost:8082/swagger-ui/index.html`
- Organization Service Swagger: `http://localhost:8083/swagger-ui/index.html`
- HR Service Swagger: `http://localhost:8084/swagger-ui/index.html`
- Document Service Swagger: `http://localhost:8085/swagger-ui/index.html`
- Auth Service Swagger: `http://localhost:8086/swagger-ui/index.html`

Для пользовательской работы используйте Gateway на `http://localhost:8080`.
