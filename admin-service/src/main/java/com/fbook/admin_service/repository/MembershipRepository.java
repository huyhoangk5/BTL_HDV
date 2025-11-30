package com.fbook.admin_service.repository;

import com.fbook.admin_service.model.Membership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MembershipRepository extends JpaRepository<Membership, Long> {

    // Tìm membership của user
    Optional<Membership> findByUser_Id(Long userId);

    // Tìm membership đang active của user
    Optional<Membership> findByUser_IdAndStatus(Long userId, String status);

    // Tìm theo membership type
    List<Membership> findByMembershipType(String membershipType);

    // Tìm theo status
    List<Membership> findByStatus(String status);

    // Kiểm tra user đã có membership chưa
    boolean existsByUser_Id(Long userId);
}

