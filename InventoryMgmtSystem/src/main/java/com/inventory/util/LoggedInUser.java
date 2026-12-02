package com.inventory.util;

import com.inventory.entity.UserRole;

import java.io.Serializable;

public class LoggedInUser implements Serializable {

    private final Long id;
    private final String username;
    private final UserRole role;

    public LoggedInUser(Long id, String username, UserRole role) {
        this.id = id;
        this.username = username;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public UserRole getRole() {
        return role;
    }
}