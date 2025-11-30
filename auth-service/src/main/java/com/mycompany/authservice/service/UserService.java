package com.mycompany.authservice.service;

import com.mycompany.authservice.domain.Authority;
import com.mycompany.authservice.domain.User;
import com.mycompany.authservice.repository.AuthorityRepository;
import com.mycompany.authservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final AuthorityRepository authorityRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, AuthorityRepository authorityRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.authorityRepository = authorityRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User register(String username, String email, String password, String fullName) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username cannot be null or empty");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email cannot be null or empty");
        if (password == null || password.isBlank()) throw new IllegalArgumentException("Password cannot be null or empty");

        if (userRepository.existsByUsername(username)) throw new IllegalArgumentException("Username already used");
        if (userRepository.existsByEmail(email)) throw new IllegalArgumentException("Email already used");

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(fullName);

        // Lấy ROLE_USER hoặc tạo mới nếu chưa có
        Authority userRole = authorityRepository.findByName("ROLE_USER")
                .orElseGet(() -> authorityRepository.save(new Authority(null, "ROLE_USER")));

        user.getAuthorities().add(userRole);

        return userRepository.save(user);
    }
}
