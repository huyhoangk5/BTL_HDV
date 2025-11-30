package com.mycompany.authservice.controller;

import com.mycompany.authservice.domain.RefreshToken;
import com.mycompany.authservice.domain.User;
import com.mycompany.authservice.dto.*;
import com.mycompany.authservice.repository.UserRepository;
import com.mycompany.authservice.security.TokenProvider;
import com.mycompany.authservice.service.RefreshTokenService;
import com.mycompany.authservice.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final TokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final UserService userService;
    private final UserRepository userRepository;


    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        try {
            User created = userService.register(req.getUsername(), req.getEmail(), req.getPassword(), req.getFullName());
            return ResponseEntity.status(HttpStatus.CREATED).body(java.util.Map.of("message","User registered", "id", created.getId()));
        } catch (IllegalArgumentException ex) {

            return ResponseEntity.badRequest().body(java.util.Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
            );
            SecurityContextHolder.getContext().setAuthentication(authentication);

            String jwt = tokenProvider.createAccessToken(authentication);
            User user = userRepository.findOneByUsername(authentication.getName()).orElseThrow();

            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);
            
            // Lấy role đầu tiên của user
            String role = user.getAuthorities().isEmpty() ? "USER" : 
                         user.getAuthorities().iterator().next().getName();

            return ResponseEntity.ok(new AuthResponse(jwt, refreshToken.getToken(), "Bearer", 
                                                     user.getUsername(), role, user.getId()));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(java.util.Map.of("error","Invalid credentials"));
        }
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshRequest body) {
        String incomingRefreshToken = body.getRefreshToken();
        return refreshTokenService.findByToken(incomingRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(rt -> {
                    User user = rt.getUser();
                    refreshTokenService.remove(rt);
                    RefreshToken newRefresh = refreshTokenService.createRefreshToken(user);

                    Authentication auth = new UsernamePasswordAuthenticationToken(user.getUsername(), null,
                            user.getAuthorities().stream().map(a -> new org.springframework.security.core.authority.SimpleGrantedAuthority(a.getName())).toList());
                    String newAccessToken = tokenProvider.createAccessToken(auth);

                    return ResponseEntity.ok(new AuthResponse(newAccessToken, newRefresh.getToken(), "Bearer"));
                }).orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).body((AuthResponse) java.util.Map.of("error","Refresh token not found")));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getName() != null) {
            userRepository.findOneByUsername(auth.getName()).ifPresent(u -> refreshTokenService.deleteByUserId(u.getId()));
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(java.util.Map.of("message","Logged out"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return ResponseEntity.ok(java.util.Map.of("username", auth.getName()));
    }

    @GetMapping("/user")
    public ResponseEntity<?> userAccess(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "username", authentication.getName(),
                "roles", authentication.getAuthorities()
        ));
    }

    @GetMapping("/test")
    public String test(){
        return "test";
    }

    @GetMapping("/testadmin")
    public String testad(){
        return "testadmin";
    }
}
