
package com.datachannel.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.datachannel.model.Metadata;
import com.datachannel.model.Publication;
import com.datachannel.model.User;
import com.datachannel.service.PublicationService;
import com.datachannel.service.UserService;

import dto.ApiDtos.DownloadResponse;
import dto.ApiDtos.PublicationResponse;
import dto.ApiDtos.PublishRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
public class PublicationController {

    private final PublicationService publicationService;
    private final UserService userService;

    public PublicationController(
            PublicationService publicationService,
            UserService userService) {

        this.publicationService = publicationService;
        this.userService = userService;
    }

    
    @PostMapping(
        "/api/v1/channels/{channelId}/publications"
    )
    @ResponseStatus(HttpStatus.CREATED)
    public PublicationResponse publish(
            @PathVariable String channelId,
            @Valid @RequestBody PublishRequest request) {

        User publisher = userService.getUser(
                request.publisherId()
        );

        Metadata metadata = new Metadata();

        request.metadata().forEach(metadata::add);

        Publication publication =
                publicationService.publish(
                        publisher,
                        channelId,
                        metadata,
                        request.data()
                );

        return toResponse(publication);
    }

    @GetMapping("/api/v1/publications/{publicationId}")
    public PublicationResponse getPublication(
            @PathVariable String publicationId,
            @RequestParam String subscriberId) {

        User subscriber = userService.getUser(subscriberId);

        Publication publication =
                publicationService.download(
                        subscriber,
                        publicationId
                );

        return toResponse(publication);
    }

    @GetMapping(
        "/api/v1/publications/{publicationId}/data"
    )
    public DownloadResponse download(
            @PathVariable String publicationId,
            @RequestParam String subscriberId) {

        User subscriber = userService.getUser(subscriberId);

        Publication publication =
                publicationService.download(
                        subscriber,
                        publicationId
                );

        return new DownloadResponse(
                publication.getPublicationId(),
                publication.getMetadata(),
                publication.getData()
        );
    }

    @GetMapping("/api/v1/channels/{channelId}/publications")
    public Page<PublicationResponse> getChannelPublications(
            @PathVariable String channelId,
            @RequestParam String subscriberId,
            @PageableDefault(
                size = 20,
                sort = "publishedAt",
                direction = Sort.Direction.DESC
            ) Pageable pageable) {

        User subscriber = userService.getUser(subscriberId);

        return publicationService
            .getChannelPublications(subscriber, channelId, pageable)
            .map(PublicationController::toResponse);
    }

    private static PublicationResponse toResponse(
            Publication publication) {

        return new PublicationResponse(
                publication.getPublicationId(),
                publication.getChannelId(),
                publication.getPublisherId(),
                publication.getMetadata(),
                publication.getStatus().name(),
                publication.getPublishedAt()
        );
    }
    
    public record PublishRequest(
            @NotBlank String publisherId,
            @NotNull Map<String, String> metadata,
            @NotBlank String data
    ) {}
}
