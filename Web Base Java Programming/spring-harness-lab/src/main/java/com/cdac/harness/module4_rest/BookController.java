package com.cdac.harness.module4_rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Spring MVC REST Controller.
 * DispatcherServlet routes incoming HTTP requests here based on URL & HTTP method.
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final LibraryCatalogService catalogService;

    public BookController(LibraryCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public List<BookResponse> getBooks(@RequestParam(required = false) String author) {
        if (author != null && !author.isBlank()) {
            return catalogService.searchByAuthor(author.trim());
        }
        return catalogService.getAllBooks();
    }

    @GetMapping("/{id}")
    public BookResponse getBookById(@PathVariable Long id) {
        return catalogService.getBookById(id);
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(@RequestBody CreateBookRequest request) {
        BookResponse created = catalogService.addBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}/availability")
    public BookResponse updateAvailability(
            @PathVariable Long id,
            @RequestParam boolean available) {
        return catalogService.toggleAvailability(id, available);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        catalogService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}
