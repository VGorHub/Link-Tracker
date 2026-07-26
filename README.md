# LinkTracker

LinkTracker – бот, который отслеживает изменения на веб-страницах и оперативно информирует пользователя о них.

## Документация

- [Выпускная квалификационная работа и полный перечень иллюстраций](./docs/README.md)
- [ВКР в формате PDF](./docs/thesis/gorokhov-v-i-thesis.pdf)

![Диаграмма компонентов LinkTracker](./docs/figures/figure-2.3-component-diagram.png)

Полезную для разработки проекта информацию вы можете найти в файле [HELP.md](./HELP.md).

## Инструкция для куратора по запуску

## Запуск через Docker Compose

1. Создать файл `.env` в корне проекта со следующими переменными:

   ```dotenv
   TELEGRAM_TOKEN=your_telegram_bot_token
   GITHUB_TOKEN=your_github_token
   STACKOVERFLOW_KEY=your_stackoverflow_key
   STACKOVERFLOW_ACCESS_KEY=your_stackoverflow_access_key
   HUGGINGFACE_TOKEN=your_huggingface_token
   HUGGINGFACE_MODEL=your_huggingface_model
   MAX_ENABLED=false
   MAX_TOKEN=your_max_bot_token
   VK_ENABLED=true
   VK_TOKEN=your_vk_community_token
   VK_GROUP_ID=your_vk_group_id
   ```

   Значения секретов заменить на актуальные. `HUGGINGFACE_MODEL` — summarization-модель HuggingFace Inference API.

## Поддерживаемые источники ссылок

* `github.com` — отслеживание репозиториев (новые issues и pull requests);
* `stackoverflow.com` — отслеживание вопросов (новые ответы и комментарии);
* `tusur.ru` — отслеживание страниц сайта ТУСУР: для страниц с новостями отслеживается появление новых публикаций,
  для остальных страниц — изменение содержимого.

Актуальный список с примерами доступен в боте по команде `/sources`.

## Каналы уведомлений

Бот поддерживает три канала доставки: Telegram, VK (сообщения сообщества) и мессенджер MAX
(Bot API `https://botapi.max.ru`).

* Telegram и VK включены по умолчанию (`TELEGRAM_ENABLED=true`, `VK_ENABLED=true`).
* Для VK нужны `VK_TOKEN` (ключ доступа сообщества с правом «сообщения сообщества») и `VK_GROUP_ID` —
  выдаются в настройках сообщества: «Управление → Работа с API». Там же нужно включить Bots Long Poll API
  (версия 5.199, событие «Входящее сообщение»). Без токена канал просто молчит, бот при этом работает.
* MAX включается переменными `MAX_ENABLED=true` и `MAX_TOKEN` (токен выдаёт [@MasterBot](https://max.ru) в MAX;
  получение токена доступно только ИП/юрлицам).
* Команды бота (`/start`, `/track`, `/list` и т.д.) работают одинаково во всех мессенджерах: входящие сообщения
  конвертируются в общий формат и обрабатываются тем же `CommandDispatcher`.
* Канал фиксируется при регистрации чата (`/start`) и хранится в БД (пара `channel` + `chat_id`),
  поэтому уведомления об обновлениях приходят только в тот мессенджер, где чат зарегистрирован.
* Нюанс VK: бот не может написать пользователю первым — нужно самому открыть диалог с сообществом
  (кнопка «Сообщение» / «Разрешить сообщения») и отправить `/start`.

2. Поднять весь проект одной командой:
   Убедиться что свободны порты: scrapper `8081`, bot `8080`, ai-agent `8082`, Kafka UI `8090`.

   ```shell
   docker compose up --build
   ```

