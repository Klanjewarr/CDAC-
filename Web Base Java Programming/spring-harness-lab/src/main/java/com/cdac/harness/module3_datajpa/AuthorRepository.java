package com.cdac.harness.module3_datajpa;

import com.cdac.harness.module2_hibernate.Author;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Extending JpaRepository gives you save(), findById(), findAll(), deleteById(),
 * pagination, and sorting with ZERO implementation code.
 */
public interface AuthorRepository extends JpaRepository<Author, Long> {
    Optional<Author> findByNameIgnoreCase(String name);
}
