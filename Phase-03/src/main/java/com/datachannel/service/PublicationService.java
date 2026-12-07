package com.datachannel.service;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.datachannel.enums.*;
import com.datachannel.exception.DataChannelException;
import com.datachannel.model.*;
import com.datachannel.repository.*;

import com.datachannel.repository.ChannelRepository;
import com.datachannel.repository.UserRepository;
import com.datachannel.repository.PublicationRepository;

@Service
public class PublicationService {

    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;
    private final PublicationRepository publicationRepository;

    public PublicationService(
            ChannelRepository channelRepository,
            UserRepository userRepository,
            PublicationRepository publicationRepository) {

        this.channelRepository = channelRepository;
        this.userRepository = userRepository;
        this.publicationRepository = publicationRepository;
    }

    @Transactional
    public Publication publish(
            User publisher,
            String channelId,
            Metadata metadata,
            String data) {

        if (!publisher.hasRole(Role.PUBLISHER)) {
            throw new DataChannelException(
                "Only Publisher can publish data");
        }

        Channel channel = channelRepository.findById(channelId)
            .orElseThrow(() ->
                new DataChannelException("Channel not found"));

        if (!channel.canPublish(publisher.getUserId())) {
            throw new DataChannelException(
                "Publisher is not assigned to this channel");
        }

        User managedPublisher = userRepository
            .findById(publisher.getUserId())
            .orElseThrow(() ->
                new DataChannelException("Publisher not found"));

        Publication publication = new Publication(
            UUID.randomUUID().toString(),
            channel,
            managedPublisher,
            metadata,
            data
        );

        publication.setStatus(PublicationStatus.PUBLISHED);

        return publicationRepository.save(publication);
    }

    @Transactional(readOnly = true)
    public Publication download(
            User subscriber,
            String publicationId) {

        if (!subscriber.hasRole(Role.SUBSCRIBER)) {
            throw new DataChannelException(
                "Only Subscriber can download data");
        }

        Publication publication = publicationRepository
            .findById(publicationId)
            .orElseThrow(() ->
                new DataChannelException("Publication not found"));

        Channel channel = channelRepository
            .findById(publication.getChannelId())
            .orElseThrow(() ->
                new DataChannelException("Channel not found"));

        if (!channel.canSubscribe(subscriber.getUserId())) {
            throw new DataChannelException(
                "Subscriber is not assigned to this channel");
        }

        return publication;
    }

    @Transactional(readOnly = true)
    public Page<Publication> getChannelPublications(
            User subscriber,
            String channelId,
            Pageable pageable) {

        if (!subscriber.hasRole(Role.SUBSCRIBER)) {
            throw new DataChannelException(
                "Only Subscriber can view publications");
        }

        Channel channel = channelRepository.findById(channelId)
            .orElseThrow(() ->
                new DataChannelException("Channel not found"));

        if (!channel.canSubscribe(subscriber.getUserId())) {
            throw new DataChannelException(
                "Subscriber is not assigned to this channel");
        }

        return publicationRepository
            .findByChannel_ChannelId(channelId, pageable);
    }
}