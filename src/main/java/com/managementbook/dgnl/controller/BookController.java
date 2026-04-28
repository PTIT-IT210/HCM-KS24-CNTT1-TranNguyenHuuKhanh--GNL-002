package com.managementbook.dgnl.controller;

import com.managementbook.dgnl.model.Book;
import com.managementbook.dgnl.service.BookService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/books")
public class BookController {

    @Autowired
    private BookService bookService;

    // Display book list with sorting and search
    @GetMapping
    public String listBooks(
            @RequestParam(name = "sortBy", defaultValue = "title") String sortBy,
            @RequestParam(name = "sortDirection", defaultValue = "asc") String sortDirection,
            @RequestParam(name = "search", defaultValue = "") String search,
            Model model) {

        // Get books with sorting and search
        List<Book> books = bookService.getBooks(sortBy, sortDirection, search);

        model.addAttribute("books", books);
        model.addAttribute("search", search);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDirection", sortDirection);
        model.addAttribute("nextSortDirection", "asc".equalsIgnoreCase(sortDirection) ? "desc" : "asc");

        return "books/list";
    }

    // Show add form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("book", new Book());
        model.addAttribute("isNew", true);
        return "books/form";
    }

    // Handle add form submission
    @PostMapping("/add")
    public String addBook(@Valid @ModelAttribute Book book, BindingResult bindingResult, Model model) {
        // Check if ISBN is unique
        if (bindingResult.hasErrors()) {
            model.addAttribute("isNew", true);
            return "books/form";
        }

        if (bookService.isbnExists(book.getIsbn())) {
            bindingResult.rejectValue("isbn", "error.isbn", "ISBN đã tồn tại trong thư viện");
            model.addAttribute("isNew", true);
            return "books/form";
        }

        bookService.createBook(book);
        return "redirect:/books";
    }

    // Show edit form
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Optional<Book> book = bookService.getBookById(id);
        if (book.isEmpty()) {
            return "redirect:/books";
        }

        model.addAttribute("book", book.get());
        model.addAttribute("isNew", false);
        return "books/form";
    }

    // Handle edit form submission
    @PostMapping("/edit/{id}")
    public String updateBook(@PathVariable("id") Long id,
                             @Valid @ModelAttribute Book book,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isNew", false);
            return "books/form";
        }

        // Check if ISBN is unique (excluding current book)
        if (bookService.isbnExistsExcept(book.getIsbn(), id)) {
            bindingResult.rejectValue("isbn", "error.isbn", "ISBN đã tồn tại trong thư viện");
            model.addAttribute("isNew", false);
            return "books/form";
        }

        book.setId(id);
        bookService.updateBook(book);
        return "redirect:/books";
    }

    // Handle delete
    @GetMapping("/delete/{id}")
    public String deleteBook(@PathVariable Long id) {
        bookService.deleteBook(id);
        return "redirect:/books";
    }
}

