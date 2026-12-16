package com.datachannel.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.datachannel.model.User;
import com.datachannel.enums.Role;
import com.datachannel.repository.UserRepository;
import com.datachannel.exception.DataChannelException;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public User createUser(String name, Role role) {

        User user = new User(
            UUID.randomUUID().toString(),
            name
        );

        user.addRole(role);

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getUser(String userId) {

        return userRepository.findById(userId)
            .orElseThrow(() ->
                new DataChannelException("User not found"));
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}