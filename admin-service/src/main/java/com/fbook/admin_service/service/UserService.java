package com.fbook.admin_service.service;

import com.fbook.admin_service.model.Authority;
import com.fbook.admin_service.model.User;
import com.fbook.admin_service.repository.UserRepository;
import com.fbook.admin_service.repository.AuthorityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;

    // Users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUser(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    public User createUser(User user) {
        return userRepository.save(user);
    }

    public User updateUser(Long id, User updatedUser) {
        return userRepository.findById(id).map(u -> {
            u.setUserName(updatedUser.getUserName());
            u.setEmail(updatedUser.getEmail());
            u.setFullName(updatedUser.getFullName());
            u.setPhone(updatedUser.getPhone());
            u.setAddress(updatedUser.getAddress());
            return userRepository.save(u);
        }).orElse(null);
    }

    public User resetPassword(Long id, String newPassword) {
        return userRepository.findById(id).map(u -> {
            u.setPassword(newPassword); // Hashing nên thêm sau
            return userRepository.save(u);
        }).orElse(null);
    }

    // Authorities
    public List<Authority> getAllAuthorities() {
        return authorityRepository.findAll();
    }

    public User assignAuthorities(Long userId, Set<Authority> authorities) {
        return userRepository.findById(userId).map(u -> {
            u.setAuthorities(authorities);
            return userRepository.save(u);
        }).orElse(null);
    }

}
