package com.cdac.library.service;

import java.util.*;

import org.springframework.stereotype.Service;

import com.cdac.library.model.Book;

@Service
public class BookService {
	private final List<Book> books = new ArrayList<>();
//as there is one constructor no @Autowired needed
	public BookService() {
		super();
		books.add(new Book(1, "Java Basics", "James Gosling", true));
		books.add(new Book(2, "Spring Boot in Action", "Craig Walls", true));
	}

	public List<Book> getAllBooks() {
		return books;
	}
	public Book getBookById(int id) {
		return books.stream().filter(b->b.getId()==id).findFirst().orElseThrow(()->new IllegalArgumentException("Book not Found with id:"+id));
	}
	public Book addBook(Book book) {
		return book;
	}
	public void deleteBook(int id) {
		books.removeIf(b->b.getId()==id);
	}

}
