package com.datachannel.service;

import com.datachannel.model.User;

import com.datachannel.repository.UserRepository;
import com.datachannel.exception.DataChannelException;
import com.datachannel.enums.Role;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
    
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(String name, Role role) {

        String userId = UUID.randomUUID().toString();

        User user = new User(userId, name);
        user.addRole(role);

        userRepository.save(user);

        return user;
    }

    public User getUser(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new DataChannelException("User not found"));
    }
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}