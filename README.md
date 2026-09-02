# AIJavaMentor

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-8-47A248?logo=mongodb&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white)
![Claude](https://img.shields.io/badge/Claude-tool__use-D97757?logo=anthropic&logoColor=white)
![Anthropic SDK](https://img.shields.io/badge/Anthropic%20SDK-2.40-5382A1?logo=anthropic&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-22-DD0031?logo=angular&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI%203.0-85EA2D?logo=swagger&logoColor=black)

AI-тренажёр для подготовки к Java-собеседованиям: генерирует вопросы через **Claude от Anthropic**,
оценивает ответы **стримингом** и ведёт статистику по темам. Обращения к модели идут через
официальный **Anthropic Java SDK**. Backend на Spring Boot, frontend - Angular SPA.

## Ключевые особенности

**Обучение**

- **Три режима** - `QUIZ` (AI-оценка стримингом), `FLASHCARD` (самооценка, без обращения к модели),
  `CODE_REVIEW` (разбор кода с AI).
- **Личная статистика** - у каждого владельца своя, раздельно по темам и типам контента.

**Работа с моделью**

- **Структурный вывод через tool_use** - форсированный `tool_choice`: модель обязана вернуть JSON
  заданной формы, а enum-значения ограничены схемой. Разбора свободного текста в проекте нет вовсе.
- **Prompt caching** - системный блок кэшируется на стороне Anthropic (TTL 1 час), повторные вызовы
  платят за дешёвое чтение из кэша. Вместе со строгой схемой это позволило удержать работу
  на недорогой модели: и генерация, и оценка идут на Haiku.
- **Учёт стоимости** - входные, выходные и кэш-токены считаются раздельно по своим ценам,
  расход копится в суточном документе (`BigDecimal`, без потери точности на долях цента).
- **Стриминговый фидбек по SSE** - оценка появляется по мере генерации. Доступность провайдера
  проверяется синхронным гейтом **до** открытия потока: иначе отказ ушёл бы клиенту как `200`
  с ошибкой внутри стрима вместо честного `503`.

**Пул вопросов**

- **Ленивый долив под распределённым локом** - темы, в которые никто не заходит, не тратят денег,
  а два параллельных запроса генерируют один раз (`RLock`).
- **Кэш в Redis** - выдача в сессию идёт из Redis (cache-aside, при промахе -> MongoDB),
  ранжирование по числу выдач лежит там же.

**Доступ и расход**

- **Роли** - гость `DEMO` (без регистрации, изолированная область данных), `USER` (по ключу доступа),
  `ADMIN`. Токен в `httpOnly`-cookie, продлевается на активности; выход отзывает его отметкой
  времени - одна запись на владельца вместо списка выданных токенов.
- **Панель администратора** - расход на AI по дням, выпуск и отзыв ключей доступа, просмотр
  и чистка пула вопросов.
- **Защита от расхода** - суточный $-бюджет, лимиты демо-режима, ограничение частоты по IP,
  circuit breaker поверх retry из SDK: SDK повторяет запрос, breaker перестаёт звонить в упавший
  провайдер.
- **Сменный провайдер AI** - вся работа с моделью за швом `AiClient`, реализация Anthropic лежит
  отдельным пакетом: новый провайдер добавляется без правок в существующем коде.

## Архитектура

- **Слои** - `Controller -> Facade -> Service -> Repository`: контроллеры без бизнес-логики,
  фасады координируют сервисы и маппят домен в DTO.
- **Стратегии вместо ветвлений** - поведение, зависящее от режима, инкапсулировано
  в `LearningModeStrategy`; реализации собираются через Spring DI, новый режим добавляется
  без правки существующего кода.
- **AI за швом** - обращения к модели изолированы провайдеро-нейтральным интерфейсом `AiClient`,
  поверх него декоратор с circuit breaker.
- **Валидация аннотациями** - правила вынесены в собственные ограничения (`@AnswerLength`,
  `@AllTopicsConfigured`) вместо цепочек проверок в сервисах.
- **Сервисы не знают о безопасности** - владелец приходит в них параметром; `SecurityContext`
  читается только на границе, в контроллере через `@AuthenticationPrincipal`.

<p align="center">
  <img src="docs/AIJavaMentor.svg" alt="Архитектура AIJavaMentor" width="600">
</p>

Frontend - Angular 22 на сигналах: standalone-компоненты, `OnPush`, состояние экрана в
`signalStore`, Angular Material поверх собственных дизайн-токенов.

## API

База - `/api/v1`; полная спецификация - Swagger UI (`/swagger-ui.html`)
или [`docs/openapi.yaml`](docs/openapi.yaml).

| Метод | Путь | Описание |
|---|---|---|
| `POST` | `/auth/login` | вход по ключу доступа (JWT в cookie) |
| `GET` | `/auth/me` | текущая роль владельца |
| `POST` | `/auth/logout` | выход с отзывом токенов |
| `GET` | `/config` | клиентская конфигурация и лимиты демо-режима |
| `POST` | `/sessions` | старт сессии обучения |
| `GET` | `/sessions/{id}/next-question` | следующий вопрос |
| `POST` | `/sessions/{id}/answers` | ответ без обращения к модели (FLASHCARD) |
| `POST` | `/sessions/{id}/answers/stream` | ответ с AI-фидбеком (SSE) |
| `POST` | `/sessions/{id}/finish` | завершить сессию |
| `GET` | `/topics/stats` | статистика по темам |
| `*` | `/admin/**` | ключи доступа, пул вопросов, расход на AI, владельцы |

## Тестирование

Пирамида тестов, 188 штук; покрытие считается JaCoCo, сгенерированный Lombok код исключён
через `@Generated`.

- **Unit** (Mockito) - сервисы, стратегии, security-хелперы, утилиты; без контекста, быстрые.
- **Интеграционные** (Testcontainers) - персистентность, Redis-кэш, конкуренция (`RLock`),
  реальная цепочка security и оркестрация фасада на **настоящих Mongo и Redis**, не моках.
- **Web** (`MockMvc` + реальная security) - контроллеры: статусы, валидация, маппинг ошибок,
  проброс аргументов в фасад.


<p align="center">
  <img src="docs/jacoco.png" alt="Отчёт покрытия JaCoCo" width="800">
</p>

## Быстрый старт

**Требования:** Docker + Docker Compose, JDK 21, Node.js, ключ Anthropic API.

**1. Инфраструктура** (MongoDB `rs0` + Redis):
```bash
docker compose -f docker-compose.dev.yml up -d
```

**2. Переменные окружения** - скопировать [`.env.example`](.env.example) в `.env` и заполнить:
```bash
cp .env.example .env
```

**3. Backend** (порт 8080, dev-профиль):
```bash
./mvnw spring-boot:run
```
Swagger UI: `http://localhost:8080/swagger-ui.html`

**4. Frontend** (порт 4200, проксирует `/api` на `:8080`):
```bash
cd frontend && npm install && npm start
```

## Roadmap

- [ ] Docker + nginx, деплой на VPS
- [ ] CI/CD (GitHub Actions)
- [ ] Метрики и логи в Grafana
- [ ] Тесты фронтенда (Vitest)
- [ ] Кабинет владельца ключа со своей статистикой
- [ ] Аналитика по владельцам в панели администратора
- [ ] Email-уведомления владельцам ключей доступа
- [ ] Ротация вопросов для разнообразия пула
- [ ] Тёмная и светлая темы
- [ ] Режим LIVECODING с редактором кода
