
package com.datachannel.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.datachannel.model.Channel;
import com.datachannel.model.User;
import com.datachannel.service.ChannelService;
import com.datachannel.service.UserService;

import dto.ApiDtos.AssignPermissionRequest;
import dto.ApiDtos.ChannelResponse;
import dto.ApiDtos.CreateChannelRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
@RestController
@RequestMapping("/api/v1/channels")
public class ChannelController {

    private final ChannelService channelService;
    private final UserService userService;

    public ChannelController(
            ChannelService channelService,
            UserService userService) {

        this.channelService = channelService;
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChannelResponse createChannel(
            @Valid @RequestBody CreateChannelRequest request) {

        User admin = userService.getUser(request.adminUserId());

        Channel channel = channelService.createChannel(
                admin,
                request.channelName()
        );

        return toResponse(channel);
    }

    @GetMapping
    public List<ChannelResponse> getAllChannels() {

        return channelService.getAllChannels()
                .stream()
                .map(ChannelController::toResponse)
                .toList();
    }

    @PostMapping("/{channelId}/publishers")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignPublisher(
            @PathVariable String channelId,
            @Valid @RequestBody AssignPermissionRequest request) {

        User admin = userService.getUser(request.adminUserId());
        User publisher = userService.getUser(request.userId());

        channelService.assignPublisher(
                admin, channelId, publisher
        );
    }

    @PostMapping("/{channelId}/subscribers")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void assignSubscriber(
            @PathVariable String channelId,
            @Valid @RequestBody AssignPermissionRequest request) {

        User admin = userService.getUser(request.adminUserId());
        User subscriber = userService.getUser(request.userId());

        channelService.assignSubscriber(
                admin, channelId, subscriber
        );
    }

    private static ChannelResponse toResponse(Channel channel) {
        return new ChannelResponse(
                channel.getChannelId(),
                channel.getChannelName()
        );
    }
    
    public record CreateChannelRequest(
            @NotBlank String adminUserId,
            @NotBlank String channelName
    ) {}

    public record AssignPermissionRequest(
            @NotBlank String adminUserId,
            @NotBlank String userId
    ) {}
}
