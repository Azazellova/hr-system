# HR System — микросервисная архитектура

Проект состоит из пяти Spring Boot микросервисов и API Gateway:

- **Auth Service** — вход, сессии, роли и централизованная проверка доступа.
- **Employee Service** — карточки сотрудников и рабочее время.
- **Organization Service** — подразделения, иерархия, руководители и должности.
- **HR Service** — кадровые процессы и расчётные операции.
- **Document Service** — кадровые документы.
- **Gateway** — единая внешняя точка входа на `http://localhost:8080`.

Каждый сервис использует собственную базу данных. Между сервисами нет общих JPA-связей: взаимодействие выполняется через HTTP API и ID.

## Запуск в Windows PowerShell

1. Скопируйте `.env.example` в `.env`.
2. Замените все значения `CHANGE_ME...` на собственные секреты и пароли. Для `TEMP_PASSWORD_SECRET_KEY` укажите Base64-строку, декодирующуюся в 16, 24 или 32 байта (рекомендуется 32 байта для AES-256).
3. Убедитесь, что Docker Desktop запущен.
4. Из корня проекта выполните:

```powershell
docker compose up -d --build
```

Проверить контейнеры:

```powershell
docker compose ps
```

Посмотреть логи конкретного сервиса:

```powershell
docker compose logs --tail 100 auth-service
```

Остановить контейнеры:

```powershell
docker compose down
```

Данные БД сохраняются в Docker volumes. `docker compose down -v` удалит тома и данные — не используйте эту команду, если данные нужно сохранить.

## Секреты

`AUTH_INTERNAL_SECRET` — общий секрет внутренних запросов Auth Service к Employee Service и Organization Service и внутреннего subrequest Gateway к Auth Service. Он обязателен: без него Compose не запустит приложение. Внутренний секрет не должен передаваться пользовательским клиентам.

`.env` исключён из Git и не должен попадать в архивы или репозиторий. Для публикации используйте только `.env.example`.

## Модель доступа

- HR: полный доступ.
- Сотрудник: чтение собственных данных и документов.
- Руководитель: определяется динамически по `manager_id` в Organization Service; может читать только записи сотрудников и подразделений своего подразделения и всех дочерних подразделений.
- Изменяющие операции доступны только HR.

Руководителю не открываются общие списки и полное дерево организации, потому что существующие endpoints возвращают неотфильтрованные данные. Доступ к ним можно расширить после реализации серверной фильтрации в соответствующем сервисе.

## Ограничения проверки

Архив содержит изменения исходников и конфигурации, но не является подтверждением успешной сборки. После распаковки выполните Docker build и проверьте сценарии авторизации в локальной среде.

## Запуск с Auth Service

1. Скопируйте `.env.example` в `.env`.
2. Замените `POSTGRES_PASSWORD`, `BOOTSTRAP_HR_PASSWORD`, `AUTH_INTERNAL_SECRET` и `TEMP_PASSWORD_SECRET_KEY` собственными секретами. `TEMP_PASSWORD_SECRET_KEY` должен оставаться Base64-ключом AES длиной 32 байта после декодирования.
3. Убедитесь, что `BOOTSTRAP_HR_EMPLOYEE_ID` соответствует существующему сотруднику в Employee Service, а `BOOTSTRAP_HR_ROLE_ID` соответствует роли HR (1).
4. Запустите из корня проекта: `docker compose up --build`.
5. API Gateway доступен на `http://localhost:8080`.

Файл `.env` содержит секреты и не должен добавляться в Git. Для первоначальной учётной записи HR задайте пароль длиной не менее 12 символов.


## Порты и Swagger

В Docker опубликованы следующие порты:

| Компонент | Адрес |
|---|---|
| Gateway | `http://localhost:8080` |
| Employee Service | `http://localhost:8082` |
| Organization Service | `http://localhost:8083` |
| HR Service | `http://localhost:8084` |
| Document Service | `http://localhost:8085` |
| Auth Service | `http://localhost:8086` |

Порты микросервисов и PostgreSQL привязаны к `127.0.0.1`: они доступны с компьютера разработчика, но не публикуются на внешние сетевые интерфейсы. В production эти публикации следует убрать и оставить единственной внешней точкой входа Gateway.

Swagger UI каждого сервиса открывается напрямую:

- Employee: `http://localhost:8082/swagger-ui/index.html`
- Organization: `http://localhost:8083/swagger-ui/index.html`
- HR: `http://localhost:8084/swagger-ui/index.html`
- Document: `http://localhost:8085/swagger-ui/index.html`
- Auth: `http://localhost:8086/swagger-ui/index.html`

Swagger намеренно не проксируется через Gateway: у всех приложений одинаковые пути `/swagger-ui/**` и `/v3/api-docs/**`, а объединение пяти UI под одним префиксом потребовало бы отдельной настройки base path и OpenAPI URL в каждом сервисе. Для разработки прямой доступ через loopback-порты проще и не меняет существующие API-маршруты. Через Gateway пользовательские API остаются на исходных путях.

## Запуск только PostgreSQL и сервисов из IntelliJ IDEA

1. Создайте `.env` на основе `.env.example` и заполните секреты.
2. Запустите только базы данных:

```powershell
docker compose up -d employee-db organization-db hr-db document-db auth-db
```

3. В IntelliJ IDEA откройте корневой Maven-проект и дождитесь импорта модулей.
4. Создайте Run Configuration для каждого `*ServiceApplication`.
5. Для каждого запуска задайте переменные окружения:

```text
DB_USER=postgres
DB_PASSWORD=<значение POSTGRES_PASSWORD из .env>
```

Дополнительные переменные:

- Employee Service и Organization Service: `AUTH_INTERNAL_SECRET=<тот же секрет из .env>`.
- Auth Service: `AUTH_INTERNAL_SECRET=<тот же секрет>`, `TEMP_PASSWORD_SECRET_KEY=<ключ из .env>`.
- HR Service: `EMPLOYEE_SERVICE_URL=http://localhost:8082`, `ORGANIZATION_SERVICE_URL=http://localhost:8083`, `DOCUMENT_SERVICE_URL=http://localhost:8085`.
- Auth Service: `EMPLOYEE_SERVICE_URL=http://localhost:8082`, `ORGANIZATION_SERVICE_URL=http://localhost:8083`.
- Auth Service: при необходимости задайте `BOOTSTRAP_HR_EMPLOYEE_ID`, `BOOTSTRAP_HR_ROLE_ID`, `BOOTSTRAP_HR_LOGIN`, `BOOTSTRAP_HR_PASSWORD`. Если все четыре переменные не заданы, начальная учётная запись не создаётся.

Порты по умолчанию уже заданы в `application.yml`; переменная `SERVER_PORT` нужна только для их переопределения. При локальном запуске адреса БД по умолчанию — `localhost:5433`–`localhost:5437`, а URL межсервисных клиентов — `localhost`.

После запуска всех пяти приложений из IntelliJ IDEA можно отдельно поднять Nginx Gateway, который будет обращаться к приложениям на хост-машине:

```powershell
docker compose --profile ide up -d gateway-ide
```

Профиль `ide` использует `host.docker.internal` и не запускает Docker-копии Java-сервисов. Для остановки только этого Gateway выполните `docker compose --profile ide stop gateway-ide`. Не запускайте одновременно `gateway` и `gateway-ide`: оба занимают порт 8080.

## Проверка Maven

Из корня проекта:

```powershell
.\mvnw.cmd -B -ntp clean verify
```

Или при установленном Maven:

```powershell
mvn -B -ntp clean verify
```

В текущей среде Maven Wrapper не смог скачать Maven 3.9.9 с Maven Central из-за сетевой ошибки. Поэтому XML POM и структуру конфигурации удалось проверить, но успешная компиляция и тесты не подтверждены. После восстановления доступа к Maven Central выполните указанную команду до запуска Docker-сборки.
