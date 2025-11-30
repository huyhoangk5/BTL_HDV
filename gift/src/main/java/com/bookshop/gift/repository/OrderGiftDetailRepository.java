package com.bookshop.gift.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bookshop.gift.entity.OrderGiftDetail;

public interface OrderGiftDetailRepository extends JpaRepository<OrderGiftDetail, Long> {
	List<OrderGiftDetail> findByOrderGift_OrderGiftId(Long orderGiftId);
}
