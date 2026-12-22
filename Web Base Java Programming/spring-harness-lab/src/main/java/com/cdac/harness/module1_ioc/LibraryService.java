package com.cdac.harness.module1_ioc;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @Service marks this as a Spring-managed business logic bean.
 * Spring injects BookCatalog automatically via the constructor (Constructor Injection).
 */
@Service
public class LibraryService {

    private final BookCatalog bookCatalog;

    public LibraryService(BookCatalog bookCatalog) {
        this.bookCatalog = bookCatalog;
    }

    public void registerBook(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Book title must not be blank");
        }
        bookCatalog.addTitle(title.trim());
    }

    public List<String> listBooks() {
        return bookCatalog.findAllTitles();
    }
}
