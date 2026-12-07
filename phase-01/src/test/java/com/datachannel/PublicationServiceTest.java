package com.datachannel;

import com.datachannel.enums.Role;
import com.datachannel.model.*;
import com.datachannel.repository.*;
import com.datachannel.service.*;
import com.datachannel.exception.DataChannelException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PublicationServiceTest {

    @Test
    void publisherCanPublishData() {

        UserRepository users = new UserRepository();
        ChannelRepository channels = new ChannelRepository();
        PublicationRepository publications =
                new PublicationRepository();

        UserService userService = new UserService(users);

        ChannelService channelService =
                new ChannelService(channels);

        PublicationService service =
                new PublicationService(channels, publications);

        User admin = userService.createUser("Admin", Role.ADMIN);
        User publisher =
                userService.createUser("Publisher", Role.PUBLISHER);

        Channel channel =
                channelService.createChannel(admin, "TestChannel");

        channelService.assignPublisher(
                admin, channel.getChannelId(), publisher);

        Metadata metadata = new Metadata();
        metadata.add("projectId", "PRJ-001");

        Publication result = service.publish(
                publisher,
                channel.getChannelId(),
                metadata,
                "{\"name\":\"Pump\"}"
        );

        assertNotNull(result.getPublicationId());
        assertEquals("PUBLISHED", result.getStatus().name());
    }

    @Test
    void unauthorizedPublisherCannotPublish() {

        UserRepository users = new UserRepository();
        ChannelRepository channels = new ChannelRepository();
        PublicationRepository publications =
                new PublicationRepository();

        UserService userService = new UserService(users);

        ChannelService channelService =
                new ChannelService(channels);

        PublicationService service =
                new PublicationService(channels, publications);

        User admin = userService.createUser("Admin", Role.ADMIN);

        User publisher =
                userService.createUser("Publisher", Role.PUBLISHER);

        Channel channel =
                channelService.createChannel(admin, "TestChannel");

        Metadata metadata = new Metadata();

        assertThrows(
                DataChannelException.class,
                () -> service.publish(
                        publisher,
                        channel.getChannelId(),
                        metadata,
                        "Test Data"
                )
        );
    }
}