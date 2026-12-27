package com.zjgsu.tfy.userservice.controller;

import com.zjgsu.tfy.userservice.entity.User;
import com.zjgsu.tfy.userservice.service.UserService;
import com.zjgsu.tfy.userservice.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.core.env.Environment;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@RefreshScope
public class UserController {

    @Resource
    private UserService userService;
    @Resource
    private PasswordEncoder passwordEncoder;
    @Resource
    private JwtUtil jwtUtil;
    @Resource
    private Environment env;

    @Value("${app.jwt.expire-ms:3600000}")
    private long jwtExpireMs;

    @Value("${app.business.open:true}")
    private boolean businessOpen;

    @PostMapping("/add")
    public String add(@RequestBody User user) {
        userService.addUser(user);
        return "success";
    }

    @PostMapping("/register")
    public String register(@RequestBody User user) {
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("USER");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userService.addUser(user);
        return "success";
    }

    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        User user = userService.findByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }
        String token = jwtUtil.generate(user.getId(), user.getUsername(), user.getRole());
        Map<String, Object> res = new HashMap<>();
        res.put("token", token);
        res.put("role", user.getRole());
        res.put("username", user.getUsername());
        return res;
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        if (user == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(user);
    }

    @GetMapping("/admin/info")
    public Map<String, Object> adminInfo() {
        Map<String, Object> res = new HashMap<>();
        res.put("msg", "admin only");
        return res;
    }

    @GetMapping("/config/test")
    public Map<String, Object> configTest() {
        Map<String, Object> res = new HashMap<>();
        res.put("env.jwtExpireMs", env.getProperty("app.jwt.expire-ms"));
        res.put("env.businessOpen", env.getProperty("app.business.open"));
        res.put("value.jwtExpireMs", jwtExpireMs);
        res.put("value.businessOpen", businessOpen);
        return res;
    }
}