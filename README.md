# LinkTracker

LinkTracker – Telegram-бот, который отслеживает изменения на веб-страницах и оперативно информирует пользователя о них.

Это шаблон проекта, который вам необходимо взять за основу для разработки своей системы.
В данном файле должна находиться инструкция для ассистента по запуску и настройке бота.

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
   ```

   Значения секретов заменить на актуальные. `HUGGINGFACE_MODEL` — summarization-модель HuggingFace Inference API.

2. Поднять весь проект одной командой:
   Убедиться что свободны порты: scrapper `8081`, bot `8080`, ai-agent `8082`, Kafka UI `8090`.

   ```shell
   docker compose up --build
   ```

