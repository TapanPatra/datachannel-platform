package com.datachannel.model;

import com.datachannel.enums.PublicationStatus;
import java.time.LocalDateTime;

public class Publication {

    private final String publicationId;
    private final String channelId;
    private final String publisherId;
    private final Metadata metadata;
    private final String data;
    private final LocalDateTime publishedAt;

    private PublicationStatus status;

    public Publication(
            String publicationId,
            String channelId,
            String publisherId,
            Metadata metadata,
            String data) {

        this.publicationId = publicationId;
        this.channelId = channelId;
        this.publisherId = publisherId;
        this.metadata = metadata;
        this.data = data;
        this.publishedAt = LocalDateTime.now();
        this.status = PublicationStatus.CREATED;
    }

    public String getPublicationId() {
        return publicationId;
    }

    public String getChannelId() {
        return channelId;
    } 
    
    public String getData() {
        return data;
    }

    public Metadata getMetadata() {
        return metadata;
    }

    public String getPublisherId() {
        return publisherId;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }
    
    public PublicationStatus getStatus() {
        return status;
    }

    public void setStatus(PublicationStatus status) {
        this.status = status;
    }
}