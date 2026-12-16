# AIJavaMentor

[![CI](https://github.com/Vldr22/ai-java-mentor/actions/workflows/ci.yml/badge.svg)](https://github.com/Vldr22/ai-java-mentor/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-8-47A248?logo=mongodb&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white)
![Claude](https://img.shields.io/badge/Claude-tool__use-D97757?logo=anthropic&logoColor=white)
![Anthropic SDK](https://img.shields.io/badge/Anthropic%20SDK-2.40.1-5382A1?logo=anthropic&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-22-DD0031?logo=angular&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI%203.0-85EA2D?logo=swagger&logoColor=black)

AI-тренажёр для подготовки к Java-собеседованиям: генерирует вопросы через **Claude от Anthropic**,
оценивает ответы **стримингом** и ведёт статистику по темам. Обращения к модели идут через
официальный **Anthropic Java SDK**. Backend на Spring Boot, frontend - Angular SPA.

<p align="center">
  <img src="docs/screenshots/quiz-feedback.png" alt="QUIZ: вопрос и AI-оценка ответа" width="600">
</p>

| | |
|---|---|
| <img src="docs/screenshots/home.png" alt="Главная: темы и личная статистика" width="450"> | <img src="docs/screenshots/code-review.png" alt="CODE_REVIEW: задача на разбор кода" width="450"> |
| <img src="docs/screenshots/session-result.png" alt="Итоги сессии" width="450"> | <img src="docs/screenshots/admin.png" alt="Панель администратора: расход на AI" width="450"> |

## Ключевые особенности

- **Три режима обучения** - `QUIZ` (AI-оценка стримингом), `FLASHCARD` (самооценка, без обращения
  к модели), `CODE_REVIEW` (разбор кода с AI).
- **Структурный вывод через tool_use** - форсированный `tool_choice`: модель возвращает JSON
  заданной формы, разбора свободного текста нет. Prompt caching удерживает стоимость вызовов низкой.
- **Стриминговый фидбек по SSE** - оценка появляется по мере генерации; доступность провайдера
  проверяется до открытия потока.
- **Контроль расхода** - учёт токенов раздельно по типам (`BigDecimal`), суточный $-бюджет,
  лимиты демо-режима, rate limiting по IP, circuit breaker поверх retry из SDK.
- **Пул вопросов** - ленивый долив под распределённым локом: генерируются только востребованные
  темы, параллельные запросы не платят дважды. Выдача из Redis-кэша, ранжирование по числу выдач.
- **Доступ и админка** - роли `DEMO` (без регистрации), `USER` (по ключу доступа), `ADMIN`;
  JWT в `httpOnly`-cookie с отзывом. Панель администратора: расход на AI, ключи, пул вопросов, владельцы.

## Архитектура

Frontend - Angular 22 на сигналах: standalone-компоненты, `OnPush`, состояние экрана в
`signalStore`, Angular Material поверх собственных дизайн-токенов.

- **Стратегии вместо ветвлений** - поведение режимов в `LearningModeStrategy`, новый режим -
  новая реализация без правки существующего кода.
- **Сменный провайдер AI** - работа с моделью за интерфейсом `AiClient`,
  реализация Anthropic - отдельным пакетом.

<p align="center">
  <img src="docs/AIJavaMentor.svg" alt="Архитектура AIJavaMentor" width="600">
</p>

## API

База - `/api/v1`; полная спецификация - Swagger UI (`/swagger-ui.html`)
или [`docs/api-docs.yaml`](docs/api-docs.yaml).

| Метод | Путь | Описание |
|---|---|---|
| `POST` | `/auth/login` | вход по ключу доступа (JWT в cookie) |
| `GET` | `/auth/me` | текущая роль владельца |
| `POST` | `/auth/logout` | выход с отзывом токенов |
| `GET` | `/config` | клиентская конфигурация и лимиты демо-режима |
| `POST` | `/sessions` | старт сессии обучения |
| `POST` | `/sessions/{id}/prepare` | подготовка вопросов (долив пула через AI при нехватке) |
| `GET` | `/sessions/{id}` | состояние сессии (восстановление прогресса после перезагрузки) |
| `GET` | `/sessions/{id}/next-question` | следующий вопрос |
| `POST` | `/sessions/{id}/answers` | ответ без обращения к модели (FLASHCARD) |
| `POST` | `/sessions/{id}/answers/stream` | ответ с AI-фидбеком (SSE) |
| `POST` | `/sessions/{id}/finish` | завершить сессию |
| `GET` | `/topics/stats` | статистика по всем темам |
| `GET` | `/topics/{topicName}/stats` | статистика по одной теме |
| `*` | `/admin/**` | ключи доступа, пул вопросов, расход на AI, владельцы |

## Тестирование

`./mvnw verify` запускает юнит-тесты с Mockito, проверки API с MockMvc и интеграционные тесты на MongoDB и Redis через Testcontainers. В PR GitHub Actions также проверяет код на секреты с помощью Gitleaks. [Отчёт покрытия JaCoCo](https://vldr22.github.io/ai-java-mentor/).

## Быстрый старт

**Требования:** Docker + Docker Compose, JDK 21, Node.js, ключ Anthropic API.

**1. Инфраструктура** (MongoDB `rs0` + Redis):
```bash
docker compose -f docker-compose.dev.yml up -d
```

**2. Настройте `.env` для локального запуска**

Из корня проекта скопируйте [шаблон](.env.example). Команды ниже рассчитаны на Bash или Git Bash в Windows.

```bash
cp .env.example .env
```

Откройте `.env` и заполните три значения:

| Переменная | Что указать |
|---|---|
| `ANTHROPIC_API_KEY` | Ваш ключ Anthropic API для генерации вопросов и оценки ответов. |
| `ADMIN_ROOT_KEY` | Длинный случайный ключ, который вы будете вводить при входе в админку. |
| `JWT_SECRET` | Сгенерируйте ключ командой ниже и вставьте всю строку вывода после `JWT_SECRET=`. |

```bash
openssl rand -base64 32
```

Команда генерирует 32 случайных байта и кодирует их в Base64. Для профиля `dev` остальные строки шаблона можно оставить как есть.

**3. Backend** (порт 8080, dev-профиль):
```bash
./mvnw spring-boot:run
```

**4. Frontend** (порт 4200, проксирует `/api` на `:8080`):
```bash
cd frontend && npm install && npm start
```

## Roadmap

- [x] CI: сборка и тестирование бэкенда в GitHub Actions, проверка секретов и публикация отчёта JaCoCo
- [ ] CD: автоматический деплой приложения на VPS с Docker и nginx
- [ ] Метрики и логи в Grafana
- [ ] Кабинет владельца ключа со своей статистикой
- [ ] Аналитика по владельцам в панели администратора
- [ ] Email-уведомления владельцам ключей доступа
- [ ] Тёмная и светлая темы
- [ ] Режим LIVECODING с редактором кода
