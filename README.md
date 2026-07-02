# Address Geocoder

Spring Boot приложение для сравнения геокодирования адресов через **Yandex Maps API** и **Dadata API**. Сервис получает текстовый адрес, запрашивает координаты у обоих провайдеров, рассчитывает расстояние между ними в метрах, сохраняет результат в MySQL и возвращает сравнение.

## Технологический стек

- Java 17
- Spring Boot 3.3
- Spring Data JPA
- Spring Web (REST)
- Spring WebClient
- MySQL 8
- Lombok
- Maven
- Docker / Docker Compose

## Требования

- JDK 17+
- Maven 3.9+
- Docker и Docker Compose (для контейнерного запуска)
- API-ключи:
  - [Yandex Geocoder API](https://developer.tech.yandex.ru/)
  - [Dadata API](https://dadata.ru/profile/)

## Быстрый запуск через Docker

1. Скопируйте файл с переменными окружения:

```bash
cp .env.example .env
```

2. Укажите реальные ключи в `.env`:

```env
YANDEX_API_KEY=ваш_ключ_yandex
DADATA_API_TOKEN=ваш_токен_dadata
DADATA_API_SECRET=ваш_секрет_dadata
```

3. Запустите приложение и MySQL:

```bash
docker compose up --build
```

Приложение будет доступно на `http://localhost:8080`.

## Локальный запуск

1. Запустите MySQL и создайте базу `geocoder` (или используйте только контейнер БД):

```bash
docker compose up mysql -d
```

2. Экспортируйте переменные окружения:

```bash
# Windows PowerShell
$env:YANDEX_API_KEY="ваш_ключ"
$env:DADATA_API_TOKEN="ваш_токен"
$env:DADATA_API_SECRET="ваш_секрет"
```

```bash
# Linux / macOS
export YANDEX_API_KEY=ваш_ключ
export DADATA_API_TOKEN=ваш_токен
export DADATA_API_SECRET=ваш_секрет
```

3. Соберите и запустите приложение:

```bash
mvn spring-boot:run
```

## REST API

### Сравнить координаты и сохранить результат

**POST** `/api/v1/geocoding/compare`

```bash
curl -X POST http://localhost:8080/api/v1/geocoding/compare \
  -H "Content-Type: application/json" \
  -d "{\"address\": \"Москва, Красная площадь, 1\"}"
```

**Пример ответа (201 Created):**

```json
{
  "id": 1,
  "address": "Москва, Красная площадь, 1",
  "yandexCoordinates": {
    "latitude": 55.753215,
    "longitude": 37.622504
  },
  "dadataCoordinates": {
    "latitude": 55.755277,
    "longitude": 37.61768
  },
  "distanceMeters": 245.67,
  "createdAt": "2026-06-29T12:00:00"
}
```

### Получить сохранённый результат по ID

**GET** `/api/v1/geocoding/{id}`

```bash
curl http://localhost:8080/api/v1/geocoding/1
```

## Структура проекта

```
src/main/java/com/geocoder/
├── AddressGeocoderApplication.java   # Точка входа
├── config/                           # WebClient и properties
├── controller/                       # REST контроллер
├── strategy/                         # Паттерн Strategy для геокодирования
│   ├── GeocodingStrategy.java        # Интерфейс стратегии
│   ├── GeocodingProvider.java        # Тип провайдера (YANDEX, DADATA)
│   ├── GeocodingStrategyRegistry.java
│   ├── yandex/                       # Стратегия Yandex Geocoder
│   └── dadata/                       # Стратегия Dadata
├── dto/                              # DTO запросов/ответов
├── exception/                        # Обработка ошибок
├── model/                            # JPA-сущность
├── repository/                       # Spring Data JPA
├── service/                          # Бизнес-логика
└── util/                             # Расчёт расстояния (Haversine)
```

## Конфигурация

Основные параметры задаются в `application.yml` и через переменные окружения:

| Переменная | Описание | По умолчанию |
|---|---|---|
| `SPRING_DATASOURCE_URL` | JDBC URL MySQL | `jdbc:mysql://localhost:3306/geocoder` |
| `SPRING_DATASOURCE_USERNAME` | Пользователь БД | `geocoder` |
| `SPRING_DATASOURCE_PASSWORD` | Пароль БД | `geocoder` |
| `YANDEX_API_KEY` | Ключ Yandex Geocoder | - |
| `DADATA_API_TOKEN` | Токен Dadata | - |
| `DADATA_API_SECRET` | Секрет Dadata | - |
| `SERVER_PORT` | Порт приложения | `8080` |

### Параметры расчёта расстояния (`distance.calculation`)

| Параметр | Описание | По умолчанию |
|---|---|---|
| `earth-radius-meters` | Радиус Земли для формулы Haversine | `6371000.0` |
| `haversine-half-angle-divisor` | Делитель для половинных углов | `2.0` |
| `central-angle-multiplier` | Множитель центрального угла | `2.0` |
| `decimal-places` | Количество знаков после запятой | `2` |

## Обработка ошибок

| HTTP-код | Ситуация |
|---|---|
| 400 | Невалидный запрос (пустой адрес) |
| 404 | Адрес не найден одним из провайдеров |
| 502 | Ошибка внешнего API (Yandex / Dadata) |
| 500 | Ошибка базы данных или непредвиденная ошибка |

## Алгоритм расчёта расстояния

Расстояние между координатами Yandex и Dadata вычисляется по формуле **Haversine**. Параметры формулы задаются в `application.yml` (секция `distance.calculation`), результат возвращается в **метрах**.

## Сборка JAR

```bash
mvn clean package -DskipTests
java -jar target/address-geocoder-1.0.0.jar
```

## Остановка Docker

```bash
docker compose down
```

Для удаления данных MySQL:

```bash
docker compose down -v
```
