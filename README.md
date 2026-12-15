# KonfiguratorPC

Конфигуратор персонального компьютера и небольшой интернет-магазин. Переписанная версия исходного
PHP/MySQL-приложения на современном Java-стеке.

## Стек

- **Java 21** + **Spring Boot 3.5** (Web, Data JPA, Security, Validation)
- **PostgreSQL** + Flyway (миграции схемы и демо-данных)
- **Thymeleaf** + **HTMX** + **Tailwind CSS** (server-side rendering, без SPA)
- **Maven**

## Возможности

- Каталог готовых компьютеров: поиск, фильтры по категории, бренду и цене, пагинация.
- Карточка товара, корзина, оформление заказа, история заказов.
- Конфигуратор ПК с проверкой совместимости:
  - сокет и чипсет процессора → материнская плата;
  - форм-фактор платы → корпус;
  - длина видеокарты → корпус;
  - сокет процессора и высота кулера → корпус;
  - тип памяти платы → модуль RAM;
  - мощность БП с запасом относительно CPU + GPU.
- Регистрация и вход (Spring Security, BCrypt), роли `USER` и `ADMIN`.
- Сохранение собранных конфигураций и заказ из сохранённой сборки.

## Запуск

### 1. База данных

Вариант через Docker:

```bash
docker compose up -d postgres
```

Или вручную в PostgreSQL:

```sql
CREATE USER konfigurator WITH PASSWORD 'konfigurator';
CREATE DATABASE konfigurator OWNER konfigurator;
```

Параметры подключения по умолчанию:

| Переменная    | Значение                                      |
|---------------|-----------------------------------------------|
| `DB_URL`      | `jdbc:postgresql://localhost:5432/konfigurator` |
| `DB_USER`     | `konfigurator`                                 |
| `DB_PASSWORD` | `konfigurator`                                 |

### 2. Приложение

```bash
mvn spring-boot:run
```

Или собрать и запустить jar:

```bash
mvn clean package
java -jar target/konfigurator-pc-0.1.0-SNAPSHOT.jar
```

Приложение: <http://localhost:8080>

Параметры подключения можно переопределить переменными окружения перед запуском:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/konfigurator"
$env:DB_USER="konfigurator"
$env:DB_PASSWORD="konfigurator"
java -jar target/konfigurator-pc-0.1.0-SNAPSHOT.jar
```

Flyway при старте создаёт схему (`V1__schema.sql`) и загружает данные из исходного MySQL-дампа
(`V2__seed.sql`). Изображения комплектующих лежат в `src/main/resources/static/images`.

> Tailwind CSS подключён через CDN, чтобы проект запускался без Node.js. Для production соберите
> CSS через Tailwind CLI и замените CDN-ссылку на локальный файл.
>
> В исходном дампе у части комплектующих (11 позиций) цена равна `0` — данные перенесены как есть.

### Демо-аккаунты

| Роль          | E-mail             | Пароль   |
|---------------|--------------------|----------|
| Пользователь  | `user@example.com` | `user123` |
| Администратор | `admin@example.com`| `admin123` |

Аккаунты создаются `DataInitializer` при первом запуске, если их ещё нет.

## Структура проекта

```
src/main/java/ru/konfigurator/pc
├── config      # Security, инициализация данных, глобальные атрибуты и обработка ошибок
├── domain      # JPA-сущности каталога, комплектующих, корзины, сборок и заказов
├── repository  # Spring Data JPA репозитории
├── service     # Каталог, конфигуратор, корзина, сборки, заказы, пользователи
└── web         # MVC-контроллеры и DTO форм

src/main/resources
├── db/migration  # Flyway: схема и демо-данные
├── static/images # Изображения товаров и комплектующих
└── templates     # Thymeleaf-шаблоны (layout, каталог, конфигуратор, корзина, заказы)
```

## Что исправлено по сравнению с исходным PHP-приложением

- Все SQL-запросы выполняются через JPA/Hibernate — устранены SQL-инъекции.
- Thymeleaf экранирует вывод — устранён XSS.
- Учётные данные БД вынесены в переменные окружения.
- Пароли хранятся в виде BCrypt-хешей, а не в открытом виде.
- Корректные внешние ключи, `AUTO_INCREMENT`/`BIGSERIAL` и транзакции.
- Проверка совместимости вынесена в сервисный слой и не зависит от AJAX-библиотеки.
- Зависимые списки конфигуратора сбрасываются при изменении предыдущего компонента.
- Добавлены валидация форм, обработка ошибок и нормальные HTTP-статусы.
- Вместо Bootstrap 3 + jQuery — Tailwind CSS + HTMX.
