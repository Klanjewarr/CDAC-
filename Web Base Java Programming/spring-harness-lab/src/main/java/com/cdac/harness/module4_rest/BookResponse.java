package com.cdac.harness.module4_rest;

import com.cdac.harness.module2_hibernate.Book;

/**
 * Response DTO sent as JSON to clients.
 * Avoids exposing Hibernate entities directly (prevents infinite recursion & lazy-load bugs).
 */
public record BookResponse(
        Long id,
        String title,
        String isbn,
        boolean available,
        String authorName
) {
    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getIsbn(),
                book.isAvailable(),
                book.getAuthor().getName()
        );
    }
}
