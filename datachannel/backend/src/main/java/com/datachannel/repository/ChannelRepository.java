package com.datachannel.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import com.datachannel.model.Channel;

public interface ChannelRepository
        extends JpaRepository<Channel, String> {

    Optional<Channel> findByChannelName(String channelName);
}