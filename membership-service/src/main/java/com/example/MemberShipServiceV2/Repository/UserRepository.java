package com.example.MemberShipServiceV2.Repository;

import com.example.MemberShipServiceV2.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Chỉ giữ lại phương thức tìm kiếm theo UserName
    Optional<User> findByUserName(String userName);
    // Tìm user theo email để xem đã tồn tại chưa
    Optional<User> findByEmail(String email);
}
