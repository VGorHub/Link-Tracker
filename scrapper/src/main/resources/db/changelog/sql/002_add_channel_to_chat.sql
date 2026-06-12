alter table telegram_chat
    add column if not exists channel varchar(16) not null default 'TELEGRAM';

alter table telegram_chat
    drop constraint if exists uk_telegram_chat_telegram_chat_id;

alter table telegram_chat
    add constraint uk_telegram_chat_channel_chat_id unique (channel, telegram_chat_id);
