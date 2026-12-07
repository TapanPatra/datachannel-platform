package com.datachannel;

import com.datachannel.enums.Role;
import com.datachannel.model.*;
import com.datachannel.repository.*;
import com.datachannel.service.*;

public class Main {

    public static void main(String[] args) {

        // 1. Initialize repositories
        UserRepository userRepository =
                new UserRepository();

        ChannelRepository channelRepository =
                new ChannelRepository();

        PublicationRepository publicationRepository =
                new PublicationRepository();

        // 2. Initialize services
        UserService userService =
                new UserService(userRepository);

        ChannelService channelService =
                new ChannelService(channelRepository);

        PublicationService publicationService =
                new PublicationService(
                        channelRepository,
                        publicationRepository
                );

        // 3. Create users
        User admin = userService.createUser(
                "Admin User", Role.ADMIN);

        User publisher = userService.createUser(
                "Publisher User", Role.PUBLISHER);

        User subscriber = userService.createUser(
                "Subscriber User", Role.SUBSCRIBER);

        // 4. Admin creates channel
        Channel channel = channelService.createChannel(
                admin, "EngineeringData");

        // 5. Admin assigns permissions
        channelService.assignPublisher(
                admin, channel.getChannelId(), publisher);

        channelService.assignSubscriber(
                admin, channel.getChannelId(), subscriber);

        // 6. Publisher creates metadata
        Metadata metadata = new Metadata();

        metadata.add("projectId", "PRJ-001");
        metadata.add("projectName", "Project Alpha");
        metadata.add("documentType", "Equipment");

        // 7. Publisher publishes data
        String data = """
                [
                  {"equipmentId":"EQ-001","name":"Pump"},
                  {"equipmentId":"EQ-002","name":"Motor"}
                ]
                """;

        Publication publication = publicationService.publish(
                publisher,
                channel.getChannelId(),
                metadata,
                data
        );

        System.out.println("Publication successful!");
        System.out.println(
                "Publication ID: " +
                publication.getPublicationId()
        );

        // 8. Subscriber downloads data
        Publication downloaded =
                publicationService.download(
                        subscriber,
                        publication.getPublicationId()
                );

        System.out.println("\nSubscriber downloaded data:");
        System.out.println(downloaded.getData());

        // 9. Display metadata
        System.out.println("\nPublication Metadata:");

        downloaded.getMetadata().getAll()
                .forEach((key, value) ->
                        System.out.println(key + " : " + value));
    }
}