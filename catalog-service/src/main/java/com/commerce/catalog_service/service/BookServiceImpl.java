package com.commerce.catalog_service.service;

import com.commerce.catalog_service.model.Book;
import com.commerce.catalog_service.repository.BookRepository;
import dto.BookFilterDTO;
import dto.BookPaginatonDTO;
import dto.BookRequest;
import dto.CommonResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import utils.ResponseUtil;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {
    private final BookRepository bookRepository;

    @Override
    public ResponseEntity<CommonResponse> getAllBooks(BookFilterDTO param) {

        Sort sort = param.getSortDir().equalsIgnoreCase("asc")
                ? Sort.by(param.getSortBy()).ascending()
                : Sort.by(param.getSortBy()).descending();

        Pageable pageable = PageRequest.of(param.getPage(), param.getSize(), sort);


        Page<Book> books = bookRepository.findBooks(param.getTitle(), param.getMinPrice(), param.getMaxPrice(), pageable);

        BookPaginatonDTO response = new BookPaginatonDTO();
        response.setContent(books.getContent());
        response.setPageSize(books.getPageable().getPageSize());
        response.setCurrentPage(books.getNumber());
        response.setTotalPages(books.getTotalPages());
        response.setTotalElements(books.getNumberOfElements());

        return ResponseUtil.success("Success Retrieve All Books", response);
    }

    @Override
    public ResponseEntity<CommonResponse> getBookByISBN(String isbn) {
        if (bookRepository.findByIsbn(isbn).isPresent()) {
            Book book = bookRepository.findByIsbn(isbn).get();
            return ResponseUtil.success("Success Retrieve Book", book);
        }
        return ResponseUtil.failed("Failed: Book Not Found");
    }

    @Override
    public ResponseEntity<CommonResponse> deleteBookByISBN(String isbn) {
        Optional<Book> book = bookRepository.findByIsbn(isbn);
        if (book.isPresent()) {
            bookRepository.delete(book.get());
            return  ResponseUtil.success("Success Delete Book", book.get());
        }
        return ResponseUtil.failed("Failed: Book Not Found");
    }

    @Override
    public ResponseEntity<CommonResponse> editBookByISBN(BookRequest bookRequest) {
        if (bookRepository.findByIsbn(bookRequest.getIsbn()).isPresent()) {
            Book book = bookRepository.findByIsbn(bookRequest.getIsbn()).get();
            book.setAuthor(bookRequest.getAuthor());
            book.setDescription(bookRequest.getDescription());
            book.setPrice(bookRequest.getPrice());
            book.setStock(book.getStock());
            book.setImageUrl(bookRequest.getImageUrl());
            book.setTitle(bookRequest.getTitle());
            bookRepository.save(book);
            return ResponseUtil.success("Success Edit Book", book);
        }
        return  ResponseUtil.failed("Failed: Book Not Found");
    }

    @Override
    public ResponseEntity<CommonResponse> createBook(BookRequest bookRequest) {
        if (bookRepository.findByIsbn(bookRequest.getIsbn()).isPresent()) {
            return  ResponseUtil.failed("Failed: Code ISBN Book Already Exists");
        }
        Book book = new Book();
        book.setIsbn(bookRequest.getIsbn());
        book.setAuthor(bookRequest.getAuthor());
        book.setDescription(bookRequest.getDescription());
        book.setPrice(bookRequest.getPrice());
        book.setStock(book.getStock());
        book.setImageUrl(bookRequest.getImageUrl());
        book.setTitle(bookRequest.getTitle());
        bookRepository.save(book);
        return ResponseUtil.success("Success Create Book", book);
    }
}
