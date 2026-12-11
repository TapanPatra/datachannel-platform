package com.datachannel.model;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;

@Entity
@Table(name = "channels")
public class Channel {

    @Id
    @Column(name = "channel_id", length = 36)
    private String channelId;

    @Column(name = "channel_name",
            nullable = false,
            unique = true)
    private String channelName;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "channel_publishers",
        joinColumns = @JoinColumn(name = "channel_id"),
        inverseJoinColumns = @JoinColumn(name = "publisher_id")
    )
    private Set<User> publishers = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "channel_subscribers",
        joinColumns = @JoinColumn(name = "channel_id"),
        inverseJoinColumns = @JoinColumn(name = "subscriber_id")
    )
    private Set<User> subscribers = new HashSet<>();

    protected Channel() {
    }

    public Channel(String channelId, String channelName) {
        this.channelId = channelId;
        this.channelName = channelName;
    }

    public String getChannelId() {
        return channelId;
    }

    public String getChannelName() {
        return channelName;
    }

    public Set<User> getPublishers() {
        return publishers;
    }

    public Set<User> getSubscribers() {
        return subscribers;
    }

    public void addPublisher(User user) {
        publishers.add(user);
    }

    public void addSubscriber(User user) {
        subscribers.add(user);
    }

    public boolean canPublish(String userId) {
        return publishers.stream()
            .anyMatch(u -> u.getUserId().equals(userId));
    }

    public boolean canSubscribe(String userId) {
        return subscribers.stream()
            .anyMatch(u -> u.getUserId().equals(userId));
    }
}