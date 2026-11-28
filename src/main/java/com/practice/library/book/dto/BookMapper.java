package com.practice.library.book.dto;

import java.util.List;

import org.springframework.stereotype.Component;

import com.practice.library.book.domain.Book;

@Component
public class BookMapper {

	public Book toEntity(CreateBookRequest request) {
	    Book book = new Book();
	    book.setTitle(request.title().trim());
	    book.setAuthor(request.author().trim());
	    book.setIsbn(request.isbn().trim());
	    book.setTotalCopies(request.totalCopies());
	    book.setAvailableCopies(request.totalCopies());
	    
	    return book;
	}

	public BookResponse toResponse(Book book) {
	    return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(), 
	                             book.getIsbn(), book.getTotalCopies(), book.getAvailableCopies(), book.isDeleted());
	}
	
	public List<BookResponse> toListResponse(List<Book> books) {
		
		return books.stream().map(this::toResponse).toList();
	}
	
	public void updateBook(Book book, UpdateBookRequest request) {
		book.setTitle(request.title().trim());
		book.setAuthor(request.author().trim());
		book.setIsbn(request.isbn().trim());
		book.updateAvailableCopies(request.totalCopies());
		book.setTotalCopies(request.totalCopies());
	}
}
