package com.zjgsu.tfy.userservice.service;

import com.zjgsu.tfy.userservice.entity.User;

public interface UserService {
    void addUser(User user);
    User getUserById(Long id);
    User findByUsername(String username);
}