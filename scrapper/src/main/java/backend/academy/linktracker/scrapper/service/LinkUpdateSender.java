package backend.academy.linktracker.scrapper.service;

import backend.academy.linktracker.api.dto.LinkUpdateRequest;

public interface LinkUpdateSender {

    void sendUpdate(LinkUpdateRequest request);
}
