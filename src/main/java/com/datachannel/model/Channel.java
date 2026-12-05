package com.datachannel.model;

import java.util.HashSet;
import java.util.Set;

public class Channel {

    private final String channelId;
    private final String channelName;

    private final Set<String> publishers;
    private final Set<String> subscribers;

    public Channel(String channelId, String channelName) {
        this.channelId = channelId;
        this.channelName = channelName;

        this.publishers = new HashSet<>();
        this.subscribers = new HashSet<>();
    }

    public String getChannelId() {
        return channelId;
    }

    public String getChannelName() {
        return channelName;
    }

    public void addPublisher(String userId) {
        publishers.add(userId);
    }

    public void addSubscriber(String userId) {
        subscribers.add(userId);
    }

    public boolean canPublish(String userId) {
        return publishers.contains(userId);
    }

    public boolean canSubscribe(String userId) {
        return subscribers.contains(userId);
    }
}