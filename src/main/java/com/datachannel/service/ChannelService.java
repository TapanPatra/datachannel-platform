package com.datachannel.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.datachannel.model.*;
import com.datachannel.enums.Role;
import com.datachannel.repository.*;
import com.datachannel.exception.DataChannelException;

@Service
public class ChannelService {

    private final ChannelRepository channelRepository;
    private final UserRepository userRepository;

    public ChannelService(
            ChannelRepository channelRepository,
            UserRepository userRepository) {

        this.channelRepository = channelRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Channel createChannel(
            User admin,
            String channelName) {

        if (!admin.hasRole(Role.ADMIN)) {
            throw new DataChannelException(
                "Only Admin can create channels");
        }

        if (channelRepository.findByChannelName(channelName)
                .isPresent()) {
            throw new DataChannelException(
                "Channel already exists");
        }

        Channel channel = new Channel(
            UUID.randomUUID().toString(),
            channelName
        );

        return channelRepository.save(channel);
    }

    @Transactional
    public void assignPublisher(
            User admin,
            String channelId,
            User publisher) {

        validateAdmin(admin);

        if (!publisher.hasRole(Role.PUBLISHER)) {
            throw new DataChannelException(
                "User must have PUBLISHER role");
        }

        Channel channel = getChannel(channelId);

        User managedPublisher = getUser(publisher.getUserId());

        channel.addPublisher(managedPublisher);
    }

    @Transactional
    public void assignSubscriber(
            User admin,
            String channelId,
            User subscriber) {

        validateAdmin(admin);

        if (!subscriber.hasRole(Role.SUBSCRIBER)) {
            throw new DataChannelException(
                "User must have SUBSCRIBER role");
        }

        Channel channel = getChannel(channelId);

        User managedSubscriber = getUser(subscriber.getUserId());

        channel.addSubscriber(managedSubscriber);
    }

    @Transactional(readOnly = true)
    public List<Channel> getAllChannels() {
        return channelRepository.findAll();
    }

    private void validateAdmin(User admin) {
        if (!admin.hasRole(Role.ADMIN)) {
            throw new DataChannelException(
                "Only Admin can perform this operation");
        }
    }

    private Channel getChannel(String channelId) {
        return channelRepository.findById(channelId)
            .orElseThrow(() ->
                new DataChannelException("Channel not found"));
    }

    private User getUser(String userId) {
        return userRepository.findById(userId)
            .orElseThrow(() ->
                new DataChannelException("User not found"));
    }
}