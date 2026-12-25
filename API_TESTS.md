# Проверка API и документооборота

Команды выполнять из корня `hr-system`.

## Все Maven-тесты

```bash
mvn test
```

## Тесты конкретных сервисов

```bash
mvn -pl services/document-service test
mvn -pl services/hr-service test
mvn -pl services/auth-service test
```

## Запуск отдельных тестовых классов

```bash
mvn -pl services/document-service -Dtest=DocumentControllerTest test
mvn -pl services/document-service -Dtest=DocumentServiceTest test
mvn -pl services/document-service -Dtest=IncreaseDocumentGeneratorTest test
mvn -pl services/organization-service -Dtest=PublicOrganizationControllerTest test
mvn -pl services/hr-service -Dtest=PublicHiringControllerTest test
mvn -pl services/hr-service -Dtest=HrRequestServiceTest test
mvn -pl services/hr-service -Dtest=IncreaseDocumentCoordinatorTest test
mvn -pl services/auth-service -Dtest=AccessServiceTest test
```

На Windows вместо `mvn` можно использовать `mvnw.cmd`, например:

```powershell
.\mvnw.cmd test
```

Тесты проверяют создание документов о повышении, больничном, отпуске и увольнении, повторное получение уже созданного документа, передачу данных для приказа о повышении, публичное получение подразделений и должностей, создание публичной заявки кандидата, создание кадровых заявок и доступ сотрудника к собственному списку заявок.
