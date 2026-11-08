package com.zjgsu.tfy.userservice.controller;

import com.zjgsu.tfy.userservice.entity.User;
import com.zjgsu.tfy.userservice.service.UserService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import javax.annotation.Resource;

@RestController
@RequestMapping("/user")
public class UserController {
    @Resource
    private UserService userService;

    @PostMapping("/add")
    public String add(@RequestBody User user){
        userService.addUser(user);
        return "success";
    }
}