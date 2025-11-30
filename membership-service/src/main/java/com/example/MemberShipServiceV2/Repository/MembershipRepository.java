package com.example.MemberShipServiceV2.Repository;

import com.example.MemberShipServiceV2.Entity.Membership;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MembershipRepository extends JpaRepository<Membership, Long> {
    // Spring Data JPA sẽ tự động tạo các phương thức CRUD (save, findById, v.v.)
}
