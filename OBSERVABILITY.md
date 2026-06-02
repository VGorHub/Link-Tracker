# Observability (мониторинг LinkTracker)

Мониторинг построен на **Pull-модели**: Prometheus периодически опрашивает эндпоинты `/metrics`
сервисов, Grafana строит дашборды поверх данных Prometheus.

## Эндпоинты метрик

|  Сервис  |                Адрес `/metrics`                 |   Формат   |
|----------|-------------------------------------------------|------------|
| scrapper | `scrapper:8081/metrics`                         | Prometheus |
| bot      | `bot:8011/metrics` (выделенный management-порт) | Prometheus |

Метрики отдаёт Spring Boot Actuator + Micrometer (`micrometer-registry-prometheus`). У всех метрик есть
common-tag `application` (имя сервиса) — по нему параметризован дашборд.

## Подключённые метрики

### RED (из коробки, `http.server.requests`)

- **Rate** — `http_server_requests_seconds_count` (запросов/с);
- **Errors** — те же серии с фильтром `status=~"5.."`;
- **Duration** — `http_server_requests_seconds_bucket` (перцентили через `histogram_quantile`).

### Бизнес-метрики Scrapper

|           Метрика           |        Тип        |                                    Лейблы                                    |                      Где инструментировано                       |
|-----------------------------|-------------------|------------------------------------------------------------------------------|------------------------------------------------------------------|
| `links_on_track_total`      | Gauge             | `tracked_source` (github/stackoverflow)                                      | `metrics/LinkMetrics` — количество ссылок в БД по домену         |
| `request_duration_ms_total` | Timer (histogram) | `scope` (external_source/database), `scope_type` (github/stackoverflow/link) | `@Timed` на `GithubClient`, `StackoverflowClient`, `LinkService` |
| `api_requests_total`        | Counter           | `source`                                                                     | `metrics/ApiRequestsInterceptor` — счётчик запросов к API        |

### Бизнес-метрики Bot

|           Метрика           |        Тип        |                      Лейблы                      |                           Где инструментировано                            |
|-----------------------------|-------------------|--------------------------------------------------|----------------------------------------------------------------------------|
| `command_requests_total`    | Counter           | `command`                                        | `commands/CommandDispatcher` — счётчик обработанных команд                 |
| `command_duration_ms_total` | Timer (histogram) | `scope` (scrapper_sync_api), `scope_type` (rest) | `@Timed` на `ScrapperClient`                                               |
| `sent_notification_total`   | Counter           | —                                                | `service/LinkUpdateNotificationService` — счётчик отправленных нотификаций |

> Примечание по именам: Micrometer сам добавляет суффикс `_total` к counter-метрикам и `_seconds` к timer-метрикам.
> Поэтому в коде counter-имена заданы без `_total` (`api_requests`, `command_requests`, `sent_notification`),
> а в Prometheus они отображаются как `api_requests_total`, `command_requests_total`, `sent_notification_total`.
> Timer `request_duration_ms_total` в Prometheus — это серии `request_duration_ms_total_seconds_{bucket,sum,count}`.

## Дашборд Grafana

`monitoring/grafana/dashboards/link-tracker.json` (uid `link-tracker`). Загружается автоматически через provisioning.

- Переменная `$app` (`Dashboard Settings → Variables`) — фильтр по приложению `bot` / `scrapper`.
- Панели: RED (Rate / Errors / Duration p50-p95-p99), память JVM по типу (heap/nonheap), активные ссылки по
  домену, перцентили scrape по источнику, запросы к API, перцентили обработки команд бота, запросы в Telegram,
  отправленные нотификации.

PromQL-запросы всех панелей — в файле [`example_pql.txt`](./example_pql.txt).

## Запуск мониторинга

Мониторинг поднимается вместе со всем стеком:

```shell
docker compose up --build
```

Доступ:

| Инструмент |          URL          |    Доступ     |
|------------|-----------------------|---------------|
| Grafana    | http://localhost:3000 | admin / admin |
| Prometheus | http://localhost:9090 | —             |

Дашборд `LinkTracker — RED & Business` появляется в Grafana автоматически (provisioning datasource + dashboard).
