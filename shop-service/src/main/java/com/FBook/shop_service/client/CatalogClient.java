package com.FBook.shop_service.client;

import com.FBook.shop_service.dto.BookDTO;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
public class CatalogClient {

    private final RestTemplate restTemplate;
    private final String url = "http://localhost:8089/api/catalog";

    public CatalogClient(RestTemplateBuilder builder) {
        this.restTemplate = builder.build();
    }
    
    public List<BookDTO> getAllBook() {
        BookDTO[] books = restTemplate.getForObject(url + "/books", BookDTO[].class);
        return Arrays.asList(books);
    }

    public BookDTO getBookById(Long bookId) {
        return restTemplate.getForObject(url + "/book/" + bookId, BookDTO.class);
    }

    public void decreaseStock(Long bookId, int quantity) {
        restTemplate.put(url + "/book/"  + bookId + "/decrease?quantity=" + quantity, null);
    }

}