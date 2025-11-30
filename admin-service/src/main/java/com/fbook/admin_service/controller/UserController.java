package com.fbook.admin_service.controller;

import com.fbook.admin_service.model.Authority;
import com.fbook.admin_service.model.User;
import com.fbook.admin_service.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class UserController {
    private final UserService userService;

    // 🔥 User APIs
    @GetMapping("/users")
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/users/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.getUser(id);
    }

    @PostMapping("/users")
    public User createUser(@RequestBody User user) {
        return userService.createUser(user);
    }

    @PutMapping("/users/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody User user) {
        return userService.updateUser(id, user);
    }

    @PutMapping("/users/{id}/reset-password")
    public User resetPassword(@PathVariable Long id, @RequestBody String newPassword) {
        return userService.resetPassword(id, newPassword);
    }

    // 🔥 Authority APIs
    @GetMapping("/authorities")
    public List<Authority> getAllAuthorities() {
        return userService.getAllAuthorities();
    }

    @PostMapping("/user-authorities/{userId}")
    public User assignAuthorities(@PathVariable Long userId, @RequestBody Set<Authority> authorities) {
        return userService.assignAuthorities(userId, authorities);
    }
}
