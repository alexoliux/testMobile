# Bank Card Management Service

Сервис для управления банковскими картами и переводами между ними. Решение реализовано на Spring Boot с безопасностью на основе JWT и разделением прав доступа на роли `ADMIN` и `USER`.

## Возможности
- **Аутентификация и авторизация**: Spring Security + JWT, роли `ADMIN` и `USER`.
- **Управление пользователями (ADMIN)**: создание, редактирование, удаление, блокировка, просмотр всех пользователей.
- **Управление картами (ADMIN)**: создание, изменение статусов, удаление, фильтрация и постраничная выдача.
- **Личный кабинет пользователя**: просмотр собственных карт с фильтрацией, запрос блокировки, переводы между своими картами.
- **Безопасность данных**: шифрование номера карты (AES-GCM), хранение хэша для проверки уникальности, маскирование при выдаче.
- **Аудит**: сохранение истории переводов между картами.

## Технологический стек
- Java 17, Spring Boot 3.2, Spring Security, Spring Data JPA
- PostgreSQL, Liquibase
- JWT (jjwt 0.12), Lombok, Springdoc OpenAPI
- Docker & Docker Compose

## Быстрый старт
### Требования
- JDK 17+
- Maven 3.9+
- Docker & Docker Compose (для контейнеризированного запуска)

### Конфигурация окружения
Ключевые параметры задаются через переменные окружения (значения по умолчанию указаны в `application.yml`):

| Переменная | Назначение | Значение по умолчанию |
|------------|------------|------------------------|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | параметры подключения к БД | `localhost`, `5432`, `bankcards`, `bankcards`, `bankcards` |
| `JWT_SECRET`, `JWT_EXPIRATION_SECONDS` | секрет и время жизни JWT | `change-me-please-change-me-please-change-me`, `3600` |
| `ENCRYPTION_SECRET`, `ENCRYPTION_SALT`, `ENCRYPTION_ITERATION_COUNT`, `ENCRYPTION_KEY_LENGTH` | параметры шифрования номеров карт | см. `application.yml` |

### Локальный запуск через Maven
```bash
mvn clean package
java -jar target/bankcards-0.0.1-SNAPSHOT.jar
```
Приложение стартует на `http://localhost:8080`.

### Запуск через Docker Compose
```bash
docker compose up --build
```
Будет поднята связка `postgres` + приложение. Конфигурацию можно изменить в `docker-compose.yml`.

## Миграции БД
Liquibase миграции лежат в `src/main/resources/db/migration`. При запуске приложения (или контейнера) миграции применяются автоматически.

## Тестирование
Для запуска юнит-тестов:
```bash
mvn test
```
Основные тесты покрывают:
- бизнес-логику переводов и работы с картами (`CardServiceImplTest`)
- регистрацию и аутентификацию (`AuthServiceImplTest`)
- сервис шифрования (`EncryptionServiceTest`)

## Документация API
- OpenAPI спецификация: `docs/openapi.yaml`
- Swagger UI после запуска: `http://localhost:8080/swagger-ui.html`

## Структура проекта (основное)
```
+-- src/main/java/com/example/bankcards
¦   +-- config        # настройки безопасности и шифрования
¦   +-- controller    # REST контроллеры
¦   +-- dto           # запросы/ответы
¦   +-- entity        # JPA сущности
¦   +-- exception     # кастомные исключения и обработчики
¦   +-- repository    # репозитории Spring Data
¦   +-- security      # JWT и security-утилиты
¦   +-- service       # сервисы и их реализации
¦   L-- util          # утилиты (шифрование, маскирование и т.д.)
+-- src/main/resources
¦   +-- application.yml
¦   L-- db/migration  # Liquibase changeLog-и
+-- docs/openapi.yaml
+-- Dockerfile
L-- docker-compose.yml
```

## Полезные замечания
- При первом запуске рекомендуется создать `ADMIN` пользователя напрямую в базе данных (выполнить INSERT с захешированным паролем) либо добавить отдельную миграцию.
- Все номера карт в базе хранятся в зашифрованном виде, а уникальность обеспечивается по хэшу (`card_number_hash`).
- Балансы и суммы переводов нормализуются до масштаба 2 знаков после запятой.

## Лицензия
Проект предоставляется «как есть» исключительно в учебных целях.
