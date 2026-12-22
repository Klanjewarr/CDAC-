package com.cdac.harness.module3_datajpa;

import com.cdac.harness.module2_hibernate.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    // Derived query methods: Spring Data generates the SQL from the method name
    Optional<Book> findByIsbn(String isbn);

    List<Book> findByAvailableTrue();

    List<Book> findByTitleContainingIgnoreCase(String keyword);

    // Custom JPQL @Query using JOIN FETCH to avoid LazyInitializationException / N+1
    @Query("SELECT b FROM Book b JOIN FETCH b.author a WHERE LOWER(a.name) = LOWER(:authorName)")
    List<Book> findAllByAuthorName(@Param("authorName") String authorName);

    @Query("SELECT b FROM Book b JOIN FETCH b.author")
    List<Book> findAllWithAuthor();
}
