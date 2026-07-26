# Документация LinkTracker

В каталоге собраны финальная выпускная квалификационная работа и иллюстрации из неё. Рисунки извлечены напрямую из финальной версии ВКР без повторного сжатия и переименованы в соответствии с нумерацией и подписями в тексте.

## Выпускная квалификационная работа

- [ВКР в формате PDF](./thesis/gorokhov-v-i-thesis.pdf) — версия для просмотра.
- [ВКР в формате DOCX](./thesis/gorokhov-v-i-thesis.docx) — редактируемая версия.

Тема: «Микросервисная система мониторинга изменений веб-ресурсов и уведомления пользователей на базе Telegram-бота».

## Архитектура системы

![Диаграмма компонентов системы](./figures/figure-2.3-component-diagram.png)

## Рисунки из ВКР

### Анализ и проектирование

| Обозначение | Наименование | Файл |
| --- | --- | --- |
| Рисунок 1.1 | Контекстная диаграмма «AS-IS» | [PNG](./figures/figure-1.1-context-as-is.png) |
| Приложение А | Диаграмма декомпозиции «AS-IS» | [PNG](./figures/appendix-a-as-is-decomposition.png) |
| Рисунок 2.1 | Диаграмма вариантов использования | [PNG](./figures/figure-2.1-use-case.png) |
| Рисунок 2.2 | Контекстная диаграмма «AS-TO-BE» | [PNG](./figures/figure-2.2-context-as-to-be.png) |
| Приложение Б | Диаграмма декомпозиции «AS-TO-BE» | [PNG](./figures/appendix-b-as-to-be-decomposition.png) |
| Рисунок 2.3 | Диаграмма компонентов системы (UML) | [PNG](./figures/figure-2.3-component-diagram.png) |
| Рисунок 2.4 | Концептуальная информационная модель данных (ER-модель) | [PNG](./figures/figure-2.4-conceptual-data-model.png) |
| Рисунок 2.5 | Логическая модель данных в нотации IDEF1X | [PNG](./figures/figure-2.5-logical-data-model.png) |
| Рисунок 2.6 | Физическая модель данных в нотации IDEF1X | [PNG](./figures/figure-2.6-physical-data-model.png) |

### Эволюция архитектуры и сценарии работы

| Обозначение | Наименование | Файл |
| --- | --- | --- |
| Рисунок 3.1 | Архитектура первого этапа: синхронный REST | [PNG](./figures/figure-3.1-stage-1-rest.png) |
| Рисунок 3.2 | Архитектура второго этапа: добавление Kafka | [PNG](./figures/figure-3.2-stage-2-kafka.png) |
| Рисунок 3.3 | Итоговая архитектура третьего этапа: добавление сервиса `ai-agent` | [PNG](./figures/figure-3.3-stage-3-ai-agent.png) |
| Рисунок 3.6 | Диаграмма последовательности типового сценария | [PNG](./figures/figure-3.6-sequence-diagram.png) |
| Рисунок 3.7 | Пример переписки пользователя с Telegram-ботом | [PNG](./figures/figure-3.7-telegram-dialog.png) |

### Наблюдаемость и нагрузочное тестирование

| Обозначение | Наименование | Файл |
| --- | --- | --- |
| Рисунок 3.4 | Дашборд Grafana с метриками системы | [PNG](./figures/figure-3.4-grafana-dashboard.png) |
| Рисунок 3.5 | Мониторинг Apache Kafka в интерфейсе Kafbat UI | [PNG](./figures/figure-3.5-kafbat-ui.png) |
| Рисунок 4.1 | Результаты JMeter с включённым кэшированием | [PNG](./figures/figure-4.1-jmeter-cache-enabled.png) |
| Рисунок 4.2 | Результаты JMeter с выключенным кэшированием | [PNG](./figures/figure-4.2-jmeter-cache-disabled.png) |
