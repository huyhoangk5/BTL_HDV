package com.fbook.admin_service.repository;

import com.fbook.admin_service.model.OrderGiftDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderGiftDetailRepository extends JpaRepository<OrderGiftDetail, Long> {
    // Tìm theo order gift id với fetch book
    @Query("SELECT ogd FROM OrderGiftDetail ogd " +
            "LEFT JOIN FETCH ogd.book " +
            "WHERE ogd.orderGift.orderGiftid = :orderGiftId")
    List<OrderGiftDetail> findByOrderGift_OrderGiftid(@Param("orderGiftId") Long orderGiftId);

    // Tìm theo book id
    List<OrderGiftDetail> findByBook_BookId(Long bookId);
}
