package com.datachannel;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.datachannel.enums.Role;
import com.datachannel.model.*;
import com.datachannel.service.*;

@SpringBootTest
@Transactional
class DataChannelPersistenceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private ChannelService channelService;

    @Autowired
    private PublicationService publicationService;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldPersistCompletePublicationWorkflow() {

        // 1. Create users
        User admin = userService.createUser(
            "Admin", Role.ADMIN);

        User publisher = userService.createUser(
            "Publisher", Role.PUBLISHER);

        User subscriber = userService.createUser(
            "Subscriber", Role.SUBSCRIBER);

        // 2. Create channel
        Channel channel = channelService.createChannel(
            admin, "Engineering");

        // 3. Assign permissions
        channelService.assignPublisher(
            admin, channel.getChannelId(), publisher);

        channelService.assignSubscriber(
            admin, channel.getChannelId(), subscriber);

        // 4. Prepare metadata
        Metadata metadata = new Metadata();
        metadata.add("Project", "DataChannel");
        metadata.add("DocumentType", "Engineering");

        // 5. Publish data
        Publication publication = publicationService.publish(
            publisher,
            channel.getChannelId(),
            metadata,
            "Sample engineering payload"
        );

        String publicationId = publication.getPublicationId();

        // Flush SQL and clear Hibernate's first-level cache
        entityManager.flush();
        entityManager.clear();

        // 6. Retrieve from database again
        User savedUser = userService.getUser(
            publisher.getUserId());

        Publication savedPublication =
            publicationService.download(
                subscriber, publicationId);

        assertNotNull(savedUser);
        assertEquals("Publisher", savedUser.getName());

        assertNotNull(savedPublication);
        assertEquals(
            "Sample engineering payload",
            savedPublication.getData());

        assertNotEquals(
            "DataChannel",
            savedPublication.getMetadata().get("Project"));
    }
}