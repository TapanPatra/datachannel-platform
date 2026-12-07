package com.datachannel.repository;

import com.datachannel.model.Publication;
import java.util.*;

import org.springframework.stereotype.Repository;
import java.util.concurrent.ConcurrentHashMap;
@Repository
public class PublicationRepository {

    private final Map<String, Publication> publications =
            new ConcurrentHashMap<>();

    public void save(Publication publication) {
        publications.put(
                publication.getPublicationId(),
                publication
        );
    }

    public Optional<Publication> findById(String publicationId) {
        return Optional.ofNullable(
                publications.get(publicationId)
        );
    }

    public List<Publication> findByChannelId(String channelId) {
        return publications.values()
                .stream()
                .filter(p -> p.getChannelId().equals(channelId))
                .toList();
    }
}