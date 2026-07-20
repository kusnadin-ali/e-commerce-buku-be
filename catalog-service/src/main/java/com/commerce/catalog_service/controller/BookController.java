package com.commerce.catalog_service.controller;

import com.commerce.catalog_service.service.BookService;
import dto.BookFilterDTO;
import dto.BookRequest;
import dto.CommonResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public ResponseEntity<CommonResponse> getBooks(@ModelAttribute BookFilterDTO param) {
        return bookService.getAllBooks(param);
    }

    @GetMapping("/{isbn}")
    public ResponseEntity<CommonResponse> getBookByISBN(@PathVariable String isbn) {
        return bookService.getBookByISBN(isbn);
    }

    @PostMapping
    public ResponseEntity<CommonResponse> createBook(@RequestBody BookRequest request) {
        return bookService.createBook(request);
    }

    @PutMapping()
    public ResponseEntity<CommonResponse> updateBook( @RequestBody BookRequest request) {
        return bookService.editBookByISBN( request);
    }

    @DeleteMapping("/{isbn}")
    public ResponseEntity<CommonResponse> deleteBook(@PathVariable String isbn) {
        return bookService.deleteBookByISBN(isbn);
    }
}
