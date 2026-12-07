package com.datachannel.service;

import com.datachannel.enums.Role;

import com.datachannel.model.Channel;
import com.datachannel.model.User;
import com.datachannel.repository.ChannelRepository;
import com.datachannel.repository.UserRepository;
import com.datachannel.exception.DataChannelException;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class ChannelService {

	private final ChannelRepository channelRepository;

	public ChannelService(ChannelRepository channelRepository) {
	    this.channelRepository = channelRepository;
	}
    
	public List<Channel> getAllChannels() {
	    return channelRepository.findAll();
	}
	
	
    public Channel createChannel(User admin, String channelName) {

        if (!admin.hasRole(Role.ADMIN)) {
            throw new DataChannelException(
                    "Only Admin can create channels");
        }

        Channel channel = new Channel(
                UUID.randomUUID().toString(),
                channelName
        );

        channelRepository.save(channel);

        return channel;
    }

    public void assignPublisher(
            User admin, String channelId, User publisher) {

        validateAdmin(admin);

        if (!publisher.hasRole(Role.PUBLISHER)) {
            throw new DataChannelException(
                    "User does not have Publisher role");
        }

        Channel channel = getChannel(channelId);

        channel.addPublisher(publisher.getUserId());
    }

    public void assignSubscriber(
            User admin, String channelId, User subscriber) {

        validateAdmin(admin);

        if (!subscriber.hasRole(Role.SUBSCRIBER)) {
            throw new DataChannelException(
                    "User does not have Subscriber role");
        }

        Channel channel = getChannel(channelId);

        channel.addSubscriber(subscriber.getUserId());
    }

    private void validateAdmin(User user) {
        if (!user.hasRole(Role.ADMIN)) {
            throw new DataChannelException(
                    "Admin permission required");
        }
    }

    private Channel getChannel(String channelId) {
        return channelRepository.findById(channelId)
                .orElseThrow(() ->
                        new DataChannelException("Channel not found"));
    }
}