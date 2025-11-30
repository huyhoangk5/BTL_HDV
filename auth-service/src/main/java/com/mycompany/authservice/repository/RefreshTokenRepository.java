package com.mycompany.authservice.repository;
import com.mycompany.authservice.domain.RefreshToken;
import com.mycompany.authservice.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    int deleteByUser(User user);
}
