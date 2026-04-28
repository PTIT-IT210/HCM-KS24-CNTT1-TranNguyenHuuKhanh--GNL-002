package com.managementbook.dgnl.service;

import com.managementbook.dgnl.model.Book;
import com.managementbook.dgnl.repository.BookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class BookService {

    @Autowired
    private BookRepository bookRepository;

    public Book createBook(Book book) {
        return bookRepository.save(book);
    }

    public Book updateBook(Book book) {
        return bookRepository.update(book);
    }

    public void deleteBook(Long id) {
        bookRepository.deleteById(id);
    }

    public Optional<Book> getBookById(Long id) {
        return bookRepository.findById(id);
    }

    public boolean isbnExists(String isbn) {
        return bookRepository.isbnExists(isbn);
    }

    public boolean isbnExistsExcept(String isbn, Long id) {
        return bookRepository.isbnExistsExcept(isbn, id);
    }

    public List<Book> getBooks(String sortBy, String sortDirection, String searchKeyword) {
        // Get all books or search results
        List<Book> books = bookRepository.search(searchKeyword);

        // Sort the books
        books = sortBooks(books, sortBy, sortDirection);

        return books;
    }

    private List<Book> sortBooks(List<Book> books, String sortBy, String sortDirection) {
        if (sortBy == null || sortBy.isEmpty()) {
            sortBy = "title";
        }
        if (sortDirection == null || sortDirection.isEmpty()) {
            sortDirection = "asc";
        }

        final String finalSortBy = sortBy;
        final boolean isAsc = "asc".equalsIgnoreCase(sortDirection);

        return books.stream()
                .sorted((b1, b2) -> {
                    int comparison = 0;
                    switch (finalSortBy) {
                        case "title":
                            comparison = b1.getTitle().compareTo(b2.getTitle());
                            break;
                        case "author":
                            comparison = b1.getAuthor().compareTo(b2.getAuthor());
                            break;
                        case "isbn":
                            comparison = b1.getIsbn().compareTo(b2.getIsbn());
                            break;
                        case "publicationYear":
                            comparison = b1.getPublicationYear().compareTo(b2.getPublicationYear());
                            break;
                        case "price":
                            comparison = b1.getPrice().compareTo(b2.getPrice());
                            break;
                        default:
                            comparison = b1.getTitle().compareTo(b2.getTitle());
                    }
                    return isAsc ? comparison : -comparison;
                })
                .collect(Collectors.toList());
    }
}

