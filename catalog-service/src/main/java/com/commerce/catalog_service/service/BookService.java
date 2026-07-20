package com.commerce.catalog_service.service;

import dto.BookFilterDTO;
import dto.BookRequest;
import dto.CommonResponse;
import org.springframework.http.ResponseEntity;

public interface BookService {

    ResponseEntity<CommonResponse> getAllBooks(BookFilterDTO param);
    ResponseEntity<CommonResponse> getBookByISBN(String id);
    ResponseEntity<CommonResponse> deleteBookByISBN(String id);
    ResponseEntity<CommonResponse> editBookByISBN( BookRequest bookRequest);
    ResponseEntity<CommonResponse> createBook(BookRequest bookRequest);
}
