# AIJavaMentor

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?logo=springboot&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-rs0-47A248?logo=mongodb&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white)
![Anthropic](https://img.shields.io/badge/Claude-tool__use-D97757?logo=anthropic&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-22-DD0031?logo=angular&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![Nginx](https://img.shields.io/badge/Nginx-alpine-009639?logo=nginx&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI_3-85EA2D?logo=swagger&logoColor=black)
![Deploy](https://img.shields.io/badge/Deploy-Timeweb_VPS-2563EB)
![CI](https://img.shields.io/badge/CI-Build_%26_Test-brightgreen?logo=github&logoColor=white)
![CD](https://img.shields.io/badge/CD-Build_%26_Deploy-brightgreen?logo=github&logoColor=white)
![Tests](https://img.shields.io/badge/tests-162-brightgreen?logo=junit5&logoColor=white)

🚀 **Live demo:** _<ссылка после деплоя на VPS>_

AI-тренажёр для подготовки к Java-собеседованиям: генерирует вопросы через **Claude**, оценивает
ответы **стримингом** и ведёт статистику по темам. Backend на Spring Boot, frontend - Angular SPA.

## Ключевые особенности

- **Три режима обучения** - `QUIZ` (AI-оценка стримингом), `FLASHCARD` (самооценка, без AI),
  `CODE_REVIEW` (ревью кода с AI).
- **Генерация вопросов через Claude** - структурный вывод через **tool_use** (гарантированный JSON),
  пул доливается по мере расхода.
- **Кэш вопросов (Redis)** - выдача в сессию идёт из Redis (cache-aside, при промахе -> MongoDB)
  для быстрого доступа.
- **Стриминговый AI-фидбек** - оценка приходит по **SSE** по мере генерации, а не одним блоком.
- **Личная статистика** - у каждого владельца своя статистика сессий по темам и типам контента.
- **Роли** - гость `DEMO` (без регистрации, изолированная область), `USER` (по ключу доступа), `ADMIN`.
- **Админка** - выдаёт ключи доступа (создание пользователей), управляет пулом вопросов и суточным
  расходом на AI.
- **Защита от расхода** - суточный $-бюджет, DEMO-лимиты, IP-rate-limit, circuit breaker вокруг провайдера.

## Архитектура

Слоистый backend `Controller -> Facade -> Service -> Repository`: контроллеры без бизнес-логики,
фасады координируют сервисы и маппят домен в DTO. Поведение по режиму инкапсулировано в стратегии
(`LearningModeStrategy`), собираемые через Spring DI - новый режим добавляется без правки
существующего кода (Open/Closed). AI изолирован за провайдеро-нейтральным швом `AiClient`, обёрнутым
декоратором с circuit breaker (Resilience4j); retry и таймауты живут ниже - в Anthropic SDK и OkHttp.
Доступность AI проверяется до вызова **отдельными гейтами**: для REST - обычным путём, для SSE -
синхронно до открытия стрима, чтобы отказ ушёл честным `503`, а не обезличенной SSE-ошибкой.
Долив пула вопросов идёт под распределённым `RLock` - два потока генерят один раз.

<p align="center">
  <img src="docs/AIJavaMentor.svg" alt="Архитектура AIJavaMentor" width="600">
</p>

## API

База - `/api/v1`; полная спецификация - Swagger UI (`/swagger-ui.html`) или
[`docs/openapi.yaml`](docs/openapi.yaml) (генерируется на сборке).

| Метод | Путь | Описание |
|---|---|---|
| `POST` | `/auth/login` | вход по ключу доступа (JWT в cookie) |
| `POST` | `/sessions` | старт сессии обучения |
| `GET` | `/sessions/{id}/next-question` | следующий вопрос |
| `POST` | `/sessions/{id}/answers` | ответ (FLASHCARD) |
| `POST` | `/sessions/{id}/answers/stream` | ответ с AI-фидбеком (SSE) |
| `POST` | `/sessions/{id}/finish` | завершить сессию |
| `GET` | `/topics/stats` | статистика по темам |
| `*` | `/admin/**` | админ: ключи, пул вопросов, расход на AI |

## Тестирование

Пирамида тестов, ~162 теста, покрытие ядра 85-100% (JaCoCo; `@Generated` от Lombok не считается):

- **Unit** (Mockito) - сервисы, стратегии, security-хелперы, утилиты; без контекста, быстрые.
- **Интеграционные** (Testcontainers) - персистентность, Redis-кэш, конкуренция (`RLock`),
  реальная цепочка security и оркестрация фасада на **настоящих Mongo и Redis**, не моках.
- **Web** (`MockMvc` + реальная security) - контроллеры: статусы, валидация, маппинг ошибок,
  проброс аргументов в фасад.

```bash
./mvnw verify   # тесты + отчёт покрытия -> target/site/jacoco/index.html
```

<!-- TODO: заменить на реальный скрин отчёта -->
![JaCoCo coverage](docs/coverage.png)

## Быстрый старт

**Требования:** Docker + Docker Compose, JDK 21, Node.js (для фронта), ключ Anthropic API.

**1. Инфраструктура** (MongoDB `rs0` + Redis):
```bash
docker compose -f docker-compose.dev.yml up -d
```

**2. Переменные окружения** - создать `.env` в корне:
```env
# Mongo
MONGO_USERNAME=aijavamentor
MONGO_PASSWORD=<пароль>
MONGO_DB=aijavamentor

# Redis
REDIS_PASSWORD=secret

# AI
AI_PROVIDER=ANTHROPIC
ANTHROPIC_API_KEY=sk-ant-...

# Security
JWT_SECRET=<base64-секрет>
ADMIN_ROOT_KEY=<root-ключ админа>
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

## Развёртывание

Multi-stage Docker (backend + собранный фронт под nginx), `docker-compose.prod.yml`; nginx терминирует
TLS (Let's Encrypt), отдаёт статику и проксирует `/api` (`proxy_buffering off` для SSE). CI/CD на GitHub
Actions: тесты на каждый PR, автодеплой на VPS при мерже в `main`. Наблюдаемость: `/actuator/health`,
метрики (Micrometer) и логи (Loki) в Grafana.

## Структура проекта

```
├── src/main/java/com/aijavamentor
│   ├── controller/          # REST + admin, без бизнес-логики
│   ├── facade/              # координация сервисов, domain -> DTO
│   ├── service/             # бизнес-логика, кэш, пул вопросов
│   ├── strategy/            # поведение по LearningMode
│   ├── client/              # AI-слой: шов, anthropic/, resilience/, tool/
│   ├── streaming/           # SSE-инфраструктура
│   ├── security/            # JWT, rate-limit, блэклист
│   └── config/              # Spring-конфигурация
├── src/test/java/...        # unit / *IT / web-тесты
├── frontend/                # Angular SPA
├── nginx/                   # reverse-proxy, TLS, статика (prod)
├── Dockerfile
├── docker-compose.dev.yml   # dev: Mongo rs0 + Redis
├── docker-compose.prod.yml  # prod: nginx + backend + БД
└── docs/                    # скриншоты, диаграммы
```

## Roadmap

- [ ] Тёмная / светлая тема
- [ ] Очистка своей статистики пользователем
- [ ] Ротация вопросов для разнообразия
- [ ] Email-уведомления владельцам ключей доступа
- [ ] Режим LIVECODING: редактор кода (Monaco) + AI-оценка
