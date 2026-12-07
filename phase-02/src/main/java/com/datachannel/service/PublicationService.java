package com.datachannel.service;

import com.datachannel.enums.PublicationStatus;
import com.datachannel.enums.Role;
import com.datachannel.model.*;
import com.datachannel.repository.*;
import com.datachannel.exception.DataChannelException;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
    @Service
public class PublicationService {

    private final ChannelRepository channelRepository;
    private final PublicationRepository publicationRepository;

    public PublicationService(
            ChannelRepository channelRepository,
            PublicationRepository publicationRepository) {

        this.channelRepository = channelRepository;
        this.publicationRepository = publicationRepository;
    }

    
    public Publication publish(
            User publisher,
            String channelId,
            Metadata metadata,
            String data) {

        if (!publisher.hasRole(Role.PUBLISHER)) {
            throw new DataChannelException(
                    "Publisher role required");
        }

        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() ->
                        new DataChannelException("Channel not found"));

        if (!channel.canPublish(publisher.getUserId())) {
            throw new DataChannelException(
                    "Publisher is not authorized for this channel");
        }

        Publication publication = new Publication(
                UUID.randomUUID().toString(),
                channelId,
                publisher.getUserId(),
                metadata,
                data
        );

        publication.setStatus(PublicationStatus.PUBLISHED);

        publicationRepository.save(publication);

        return publication;
    }

    public Publication download(
            User subscriber,
            String publicationId) {

        if (!subscriber.hasRole(Role.SUBSCRIBER)) {
            throw new DataChannelException(
                    "Subscriber role required");
        }

        Publication publication =
                publicationRepository.findById(publicationId)
                        .orElseThrow(() ->
                                new DataChannelException(
                                        "Publication not found"));

        Channel channel = channelRepository
                .findById(publication.getChannelId())
                .orElseThrow(() ->
                        new DataChannelException("Channel not found"));

        if (!channel.canSubscribe(subscriber.getUserId())) {
            throw new DataChannelException(
                    "Subscriber is not authorized for this channel");
        }

        return publication;
    }

    public List<Publication> getChannelPublications(
            User subscriber, String channelId) {

        if (!subscriber.hasRole(Role.SUBSCRIBER)) {
            throw new DataChannelException(
                    "Subscriber role required");
        }

        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() ->
                        new DataChannelException("Channel not found"));

        if (!channel.canSubscribe(subscriber.getUserId())) {
            throw new DataChannelException(
                    "Not authorized to access channel");
        }

        return publicationRepository.findByChannelId(channelId);
    }
}