# Информационно-справочная система парикмахерской

Веб-приложение для управления салоном красоты на Spring Boot с PostgreSQL.

## Технологии
- **Backend:** Java 17, Spring Boot 3.2
- **Frontend:** Thymeleaf, Bootstrap 5
- **Database:** PostgreSQL
- **Security:** Spring Security

## Требования
- Java 17+
- PostgreSQL 12+
- Maven 3.8+

## Установка

### 1. Создайте базу данных PostgreSQL:
```sql
CREATE DATABASE hairsalon;
```

### 2. Настройте подключение в `application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/hairsalon
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### 3. Запустите приложение:
```bash
mvn spring-boot:run
```

Приложение будет доступно по адресу: http://localhost:8080

## Тестовые пользователи

| Логин   | Пароль    | Роль          |
|---------|-----------|---------------|
| admin   | admin123  | Администратор |
| master  | master123 | Мастер        |
| client  | client123 | Клиент        |

## Функционал

### Клиент
- Регистрация и авторизация
- Бронирование услуг
- Просмотр своих записей
- Оставление отзывов о мастерах

### Мастер
- Просмотр записей клиентов
- Подтверждение/отмена бронирований
- Управление расписанием
- Просмотр отзывов

### Администратор
- Управление пользователями (CRUD)
- Управление услугами (CRUD)
- Управление бронированиями
- Просмотр статистики

## Структура проекта
```
src/main/java/com/hairsalon/
├── config/          # Конфигурация Spring Security
├── controller/      # Контроллеры
├── model/           # JPA сущности
├── repository/      # JPA репозитории
├── security/        # UserDetailsService
└── service/         # Бизнес-логика

src/main/resources/
├── templates/       # Thymeleaf шаблоны
├── application.properties
└── schema.sql       # SQL схема
```

