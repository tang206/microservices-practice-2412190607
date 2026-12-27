package com.zjgsu.tfy.userservice.service.impl;

import com.zjgsu.tfy.userservice.entity.User;
import com.zjgsu.tfy.userservice.mapper.UserMapper;
import com.zjgsu.tfy.userservice.service.UserService;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

@Service
public class UserServiceImpl implements UserService {
    @Resource
    private UserMapper userMapper;

    @Override
    public void addUser(User user) {
        userMapper.insert(user);
    }

    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }
    @Override
    public User findByUsername(String username) {
        return userMapper.selectByUsername(username);
    }
}