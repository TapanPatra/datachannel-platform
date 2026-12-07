package com.datachannel.model;

import com.datachannel.enums.Role;
import java.util.HashSet;
import java.util.Set;

public class User {

    private final String userId;
    private String name;
    private final Set<Role> roles;

    public User(String userId, String name) {
        this.userId = userId;
        this.name = name;
        this.roles = new HashSet<>();
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public Set<Role> getRoles() {
        return Set.copyOf(roles);
    }

    public void addRole(Role role) {
        roles.add(role);
    }

    public boolean hasRole(Role role) {
        return roles.contains(role);
    }
}