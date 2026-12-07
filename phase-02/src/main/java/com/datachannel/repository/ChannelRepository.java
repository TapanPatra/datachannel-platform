package com.datachannel.repository;

import com.datachannel.model.Channel;
import java.util.*;

import org.springframework.stereotype.Repository;
import java.util.concurrent.ConcurrentHashMap;
@Repository
public class ChannelRepository {

    private final Map<String, Channel> channels = new ConcurrentHashMap<>();

    public void save(Channel channel) {
        channels.put(channel.getChannelId(), channel);
    }

    public Optional<Channel> findById(String channelId) {
        return Optional.ofNullable(channels.get(channelId));
    }

    public List<Channel> findAll() {
        return new ArrayList<>(channels.values());
    }
}