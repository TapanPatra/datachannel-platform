package com.datachannel.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.*;

import com.datachannel.enums.PublicationStatus;

@Entity
@Table(name = "publications")
public class Publication {

    @Id
    @Column(name = "publication_id", length = 36)
    private String publicationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "channel_id", nullable = false)
    private Channel channel;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "publisher_id", nullable = false)
    private User publisher;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "publication_metadata",
        joinColumns = @JoinColumn(name = "publication_id")
    )
    @MapKeyColumn(name = "metadata_key", length = 100)
    @Column(name = "metadata_value", columnDefinition = "TEXT")
    private Map<String, String> metadata = new HashMap<>();

    @Column(name = "data_payload",
            columnDefinition = "LONGTEXT",
            nullable = false)
    private String data;

    @Enumerated(EnumType.STRING)
    private PublicationStatus status;

    private LocalDateTime publishedAt;

    protected Publication() {
    }

    public Publication(
            String publicationId,
            Channel channel,
            User publisher,
            Metadata metadata,
            String data) {

        this.publicationId = publicationId;
        this.channel = channel;
        this.publisher = publisher;
        this.metadata.putAll(metadata.getAll());
        this.data = data;
        this.status = PublicationStatus.CREATED;
        this.publishedAt = LocalDateTime.now();
    }

    public String getPublicationId() {
        return publicationId;
    }

    public String getChannelId() {
        return channel.getChannelId();
    }

    public String getPublisherId() {
        return publisher.getUserId();
    }

    public Map<String, String> getMetadata() {
        return Map.copyOf(metadata);
    }

    public String getData() {
        return data;
    }

    public PublicationStatus getStatus() {
        return status;
    }

    public void setStatus(PublicationStatus status) {
        this.status = status;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }
}