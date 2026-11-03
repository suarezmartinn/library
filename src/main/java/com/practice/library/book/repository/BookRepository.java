package com.practice.library.book.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practice.library.book.domain.Book;

public interface BookRepository extends JpaRepository<Book, Long> {

	boolean existsByIsbn(String isbn);
	
	Book findByIdAndDeletedFalse(Long id);
	
	List<Book> findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCaseAndDeletedFalse(String title, String author);
	
	List<Book> findByDeletedFalse();
}
