package com.mycompany.authservice.repository;
import com.mycompany.authservice.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findOneByUsername(String username);
    Optional<User> findOneByEmailIgnoreCase(String email);
    boolean existsByUsername(String login);
    boolean existsByEmail(String email);
}
