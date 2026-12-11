package com.datachannel.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.datachannel.model.User;

public interface UserRepository
        extends JpaRepository<User, String> {
}