package com.bookshop.gift.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bookshop.gift.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {
	Optional<User> findByUserName(String userName);
}
