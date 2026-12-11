package com.datachannel.model;

import java.util.HashMap;
import java.util.Map;

public class Metadata {

    private final Map<String, String> properties;

    public Metadata() {
        this.properties = new HashMap<>();
    }

    public void add(String key, String value) {
        properties.put(key, value);
    }

    public String get(String key) {
        return properties.get(key);
    }

    public Map<String, String> getAll() {
        return Map.copyOf(properties);
    }
}