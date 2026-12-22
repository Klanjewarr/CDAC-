package com.cdac.harness.module2_hibernate;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class Module2HibernateTest {

    @Autowired
    private EntityManager em;

    @Test
    void entityLifecycle_transientPersistentDirtyCheckingDetachedRemoved() {
        // 1. TRANSIENT: new object not yet associated with Hibernate Session / EntityManager
        Author author = new Author("Craig Walls");
        Book book = new Book("Spring Boot in Action", "978-1617292545");
        author.addBook(book);
        assertNull(author.getId());

        // 2. PERSISTENT (Managed): em.persist() puts it in the Persistence Context
        em.persist(author); // CascadeType.ALL also persists 'book'
        em.flush();
        assertNotNull(author.getId());
        assertNotNull(book.getId());
        assertTrue(em.contains(author));

        // Dirty Checking: changing a managed entity automatically triggers SQL UPDATE on flush
        book.setTitle("Spring Boot in Action (2nd Ed)");
        em.flush();
        em.clear(); // clear 1st-level cache to force a real DB read

        Book fromDb = em.find(Book.class, book.getId());
        assertEquals("Spring Boot in Action (2nd Ed)", fromDb.getTitle());

        // 3. DETACHED: outside Persistence Context, changes are ignored unless merged
        Author managedAuthor = em.find(Author.class, author.getId());
        em.detach(managedAuthor);
        assertFalse(em.contains(managedAuthor));
        managedAuthor.setName("Should Not Auto-Save");
        em.flush();
        em.clear();

        Author reloaded = em.find(Author.class, author.getId());
        assertEquals("Craig Walls", reloaded.getName());

        // 4. REMOVED: em.remove() deletes parent + cascaded child books
        em.remove(reloaded);
        em.flush();
        assertNull(em.find(Author.class, author.getId()));
        assertNull(em.find(Book.class, book.getId()));
    }

    @Test
    void jpqlQueriesEntitiesAndRelationshipsByJavaFieldNames() {
        Author joshua = new Author("Joshua Bloch");
        joshua.addBook(new Book("Effective Java", "978-0134685991"));
        joshua.addBook(new Book("Java Concurrency in Practice", "978-0321349606"));
        em.persist(joshua);
        em.flush();
        em.clear();

        List<Book> books = em.createQuery(
                        "SELECT b FROM Book b WHERE b.author.name = :authorName ORDER BY b.title",
                        Book.class)
                .setParameter("authorName", "Joshua Bloch")
                .getResultList();

        assertEquals(2, books.size());
        assertEquals("Effective Java", books.get(0).getTitle());
    }
}
