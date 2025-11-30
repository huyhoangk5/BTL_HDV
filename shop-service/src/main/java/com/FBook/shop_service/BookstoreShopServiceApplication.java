package com.FBook.shop_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BookstoreShopServiceApplication {

	public static void main(String[] args) {

        SpringApplication.run(BookstoreShopServiceApplication.class, args);
        System.out.print("http://localhost:8083/api/");
	}

}
