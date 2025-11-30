package com.bookshop.gift.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bookshop.gift.entity.OrderGift;

public interface OrderGiftRepository extends JpaRepository<OrderGift, Long> {

	List<OrderGift> findByUser_UserId(Long userId);

	List<OrderGift> findByStatus(String status);

	@Query("SELECT o FROM OrderGift o WHERE o.user.userId = :userId ORDER BY o.createAt DESC")
	List<OrderGift> findByUserIdOrderByCreateAtDesc(@Param("userId") Long userId);

	@Query("SELECT DISTINCT o FROM OrderGift o LEFT JOIN FETCH o.orderGiftDetails d LEFT JOIN FETCH d.book WHERE o.orderGiftId = :id")
	Optional<OrderGift> findByIdWithDetails(@Param("id") Long id);

	@Query("SELECT DISTINCT o FROM OrderGift o LEFT JOIN FETCH o.orderGiftDetails d LEFT JOIN FETCH d.book")
	List<OrderGift> findAllWithDetails();
}
