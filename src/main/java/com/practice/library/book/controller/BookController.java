package com.practice.library.book.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.practice.library.book.domain.Book;
import com.practice.library.book.dto.BookMapper;
import com.practice.library.book.dto.BookResponse;
import com.practice.library.book.dto.CreateBookRequest;
import com.practice.library.book.dto.UpdateBookRequest;
import com.practice.library.book.service.BookService;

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
	
	@PostMapping
	public ResponseEntity<BookResponse> create(@Valid @RequestBody CreateBookRequest request) {
		
		Book book = bookMapper.toEntity(request);
		Book saved = bookService.create(book);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(bookMapper.toResponse(saved));
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<BookResponse> update(@PathVariable long id, @Valid @RequestBody UpdateBookRequest request) {
		
		Book updated = bookService.update(id, request);
		return ResponseEntity.ok(bookMapper.toResponse(updated));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<BookResponse> get(@PathVariable long id) {
		
		return ResponseEntity.ok(bookMapper.toResponse(bookService.get(id)));
	}
	
	@GetMapping("/search")
	public ResponseEntity<List<BookResponse>> search(
			@RequestParam(required = false) String title, 
			@RequestParam(required = false) String author) {
		
		return ResponseEntity.ok(bookMapper.toListResponse(bookService.search(title, author)));
	}
	
	@GetMapping
	public ResponseEntity<List<BookResponse>> getAll() {
		
		return ResponseEntity.ok(bookMapper.toListResponse(bookService.getAll()));
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<BookResponse> delete(@PathVariable long id) {
		
		return ResponseEntity.ok(bookMapper.toResponse(bookService.delete(id)));
	}
	
	@PostMapping("/{id}/recover")
	public ResponseEntity<BookResponse> recover(@PathVariable long id) {
		
		return ResponseEntity.ok(bookMapper.toResponse(bookService.recover(id)));
	}
}
