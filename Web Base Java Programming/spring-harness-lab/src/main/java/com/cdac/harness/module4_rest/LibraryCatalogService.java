package com.cdac.harness.module4_rest;

import com.cdac.harness.module2_hibernate.Author;
import com.cdac.harness.module2_hibernate.Book;
import com.cdac.harness.module3_datajpa.AuthorRepository;
import com.cdac.harness.module3_datajpa.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic layer combining Spring DI + Spring Data JPA + Transactions.
 */
@Service
@Transactional(readOnly = true)
public class LibraryCatalogService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;

    // Constructor Injection: Spring automatically wires both repositories
    public LibraryCatalogService(BookRepository bookRepository, AuthorRepository authorRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
    }

    public List<BookResponse> getAllBooks() {
        return bookRepository.findAllWithAuthor().stream()
                .map(BookResponse::from)
                .toList();
    }

    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        return BookResponse.from(book);
    }

    public List<BookResponse> searchByAuthor(String authorName) {
        return bookRepository.findAllByAuthorName(authorName).stream()
                .map(BookResponse::from)
                .toList();
    }

    @Transactional
    public BookResponse addBook(CreateBookRequest request) {
        if (request == null || isBlank(request.title()) || isBlank(request.isbn()) || isBlank(request.authorName())) {
            throw new IllegalArgumentException("title, isbn, and authorName are required");
        }
        String isbn = request.isbn().trim();
        if (bookRepository.findByIsbn(isbn).isPresent()) {
            throw new IllegalArgumentException("A book with ISBN '" + isbn + "' already exists");
        }

        String authorName = request.authorName().trim();
        Author author = authorRepository.findByNameIgnoreCase(authorName)
                .orElseGet(() -> authorRepository.save(new Author(authorName)));

        Book book = new Book(request.title().trim(), isbn);
        author.addBook(book);
        Book saved = bookRepository.save(book);
        return BookResponse.from(saved);
    }

    @Transactional
    public BookResponse toggleAvailability(Long id, boolean available) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        // Dirty checking automatically persists this change when the transaction commits!
        book.setAvailable(available);
        return BookResponse.from(book);
    }

    @Transactional
    public void deleteBook(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found with id: " + id);
        }
        bookRepository.deleteById(id);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
