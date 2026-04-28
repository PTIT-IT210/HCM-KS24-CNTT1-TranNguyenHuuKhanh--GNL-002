package com.managementbook.dgnl.repository;

import com.managementbook.dgnl.model.Book;
import com.managementbook.dgnl.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Repository
public class BookRepository {

    private final Map<Long, Book> bookStore = new HashMap<>();
    private Long nextId = 1L;

    public BookRepository() {
        initializeSampleData();
    }

    private void initializeSampleData() {
        addBook(new Book(null, "Sạch Code", "Robert C. Martin", "9780132350884", 2008, 500000.0));
        addBook(new Book(null, "Design Patterns", "Gang of Four", "9780201633610", 1994, 450000.0));
        addBook(new Book(null, "Spring in Action", "Craig Walls", "9781617299193", 2021, 520000.0));
        addBook(new Book(null, "Effective Java", "Joshua Bloch", "9780134685991", 2018, 480000.0));
        addBook(new Book(null, "Java Concurrency", "Brian Goetz", "9780321349606", 2006, 380000.0));
    }

    private void addBook(Book book) {
        save(book);
    }

    public Book save(Book book) {
        if (book.getId() == null) {
            book.setId(nextId++);
        }
        bookStore.put(book.getId(), book);
        return book;
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(bookStore.get(id));
    }

    public Book update(Book book) {
        if (book.getId() != null && bookStore.containsKey(book.getId())) {
            bookStore.put(book.getId(), book);
            return book;
        }
        return null;
    }

    public void deleteById(Long id) {
        bookStore.remove(id);
    }

    public List<Book> findAll() {
        return new ArrayList<>(bookStore.values());
    }

    public boolean isbnExists(String isbn) {
        return bookStore.values().stream()
                .anyMatch(book -> book.getIsbn().equals(isbn));
    }

    public boolean isbnExistsExcept(String isbn, Long id) {
        return bookStore.values().stream()
                .anyMatch(book -> book.getIsbn().equals(isbn) && !book.getId().equals(id));
    }

    public List<Book> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return findAll();
        }
        String lowerKeyword = keyword.toLowerCase();
        return bookStore.values().stream()
                .filter(book -> book.getTitle().toLowerCase().contains(lowerKeyword) ||
                        book.getAuthor().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());
    }
}

