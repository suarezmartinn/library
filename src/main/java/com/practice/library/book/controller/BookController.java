package com.practice.library.book.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.practice.library.book.domain.Book;
import com.practice.library.book.dto.BookMapper;
import com.practice.library.book.dto.BookResponse;
import com.practice.library.book.dto.CreateBookRequest;
import com.practice.library.book.dto.UpdateBookRequest;
import com.practice.library.book.service.BookService;
import com.practice.library.common.exception.BusinessRuleException;
import com.practice.library.common.exception.ResourceNotFoundException;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/books")
public class BookController {

	private final BookMapper bookMapper;
	private final BookService bookService;
	
	public BookController(BookMapper bookMapper, BookService bookService) {
		this.bookMapper = bookMapper;
		this.bookService = bookService;
	}
	
	@PostMapping("/create")
	public BookResponse create(@Valid @RequestBody CreateBookRequest request)
			throws BusinessRuleException {
		
		Book book = bookMapper.toEntity(request);
		Book saved = bookService.create(book);
		
		return bookMapper.toResponse(saved);
	}
	
	@PutMapping("/update/{id}")
	public BookResponse update(@PathVariable Long id, @Valid @RequestBody UpdateBookRequest request) 
			throws ResourceNotFoundException, BusinessRuleException {
		
		Book updated = bookService.update(id, request);
		return bookMapper.toResponse(updated);
	}
	
	@GetMapping("/get/{id}")
	public BookResponse get(@PathVariable Long id)
			throws ResourceNotFoundException {
		
		Book bookInDb = bookService.get(id);
		return bookMapper.toResponse(bookInDb);
	}
	
	@GetMapping("/getAll")
	public List<Book> getAll() {
		return bookService.getAll();
	}
	
	@DeleteMapping("/delete/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id)
			throws ResourceNotFoundException, BusinessRuleException {
		
		bookService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
