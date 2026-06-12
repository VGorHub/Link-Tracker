package backend.academy.linktracker.scrapper.repository.orm;

import backend.academy.linktracker.scrapper.entity.orm.OrmLinkEntity;
import backend.academy.linktracker.scrapper.entity.orm.OrmSubscriptionEntity;
import backend.academy.linktracker.scrapper.entity.orm.OrmTelegramChatEntity;
import backend.academy.linktracker.scrapper.model.Link;
import backend.academy.linktracker.scrapper.model.Subscription;
import backend.academy.linktracker.scrapper.model.TelegramChat;
import backend.academy.linktracker.scrapper.model.TrackedLink;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;

final class OrmRepositoryMapper {

    private OrmRepositoryMapper() {}

    static TelegramChat toDomain(OrmTelegramChatEntity entity) {
        return new TelegramChat(entity.getTelegramChatId(), entity.getChannel());
    }

    static Link toDomain(OrmLinkEntity entity) {
        return new Link(
                entity.getId(),
                entity.getUrl(),
                entity.getSourceType(),
                entity.getLastSnapshot(),
                entity.getLastCheckedAt());
    }

    static Subscription toDomain(OrmSubscriptionEntity entity) {
        List<String> tags = entity.getTags().stream().sorted().toList();
        return new Subscription(
                entity.getChat().getTelegramChatId(), entity.getLink().getId(), tags);
    }

    static TrackedLink toTrackedLink(OrmSubscriptionEntity entity) {
        List<String> tags = entity.getTags().stream().sorted().toList();
        return new TrackedLink(entity.getLink().getId(), entity.getLink().getUrl(), tags);
    }

    static OrmTelegramChatEntity toEntity(TelegramChat chat) {
        OrmTelegramChatEntity entity = new OrmTelegramChatEntity();
        entity.setTelegramChatId(chat.getId());
        entity.setChannel(chat.getChannel());
        return entity;
    }

    static void updateEntity(OrmLinkEntity entity, Link link) {
        entity.setUrl(link.getUrl());
        entity.setSourceType(link.getSource());
        entity.setLastCheckedAt(link.getLastCheckedAt());
        entity.setLastSnapshot(link.getLastSnapshot());
    }

    static OrmLinkEntity toEntity(Link link) {
        OrmLinkEntity entity = new OrmLinkEntity();
        if (link.getId() > 0) {
            entity.setId(link.getId());
        }
        updateEntity(entity, link);
        return entity;
    }

    static void updateTags(OrmSubscriptionEntity entity, Subscription subscription) {
        entity.setTags(new LinkedHashSet<>(subscription.getTags().stream()
                .sorted(Comparator.naturalOrder())
                .toList()));
    }
}
