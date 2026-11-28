package com.practice.library.support;

import java.util.List;

import com.practice.library.book.domain.Book;
import com.practice.library.book.dto.BookResponse;
import com.practice.library.book.dto.CreateBookRequest;
import com.practice.library.book.dto.UpdateBookRequest;

public final class BookMother {
	private BookMother() {}
	
	public static Book aBook() {
		return new Book(1L, "Facundo", "Domingo Faustino Sarmiento", "ARG-003", 20);
	}	
	
	
	public static CreateBookRequest aCreateBookRequest() {
		return new CreateBookRequest("Facundo", "Domingo Faustino Sarmiento", "ARG-003", 20);
	}
	
	public static UpdateBookRequest anUpdateBookRequest() {
		return new UpdateBookRequest("Facundo", "Domingo Faustino Sarmiento", "ARG-003b", 3);
	}
	
	public static BookResponse aBookResponse() {
		return new BookResponse(1L, "Facundo", "Domingo Faustino Sarmiento", "ARG-003", 20, 20, false);
	}
	
	public static List<Book> aBookList() {
		return List.of(
					aBook(),
					new Book(2L, "Galimberti", "Marcelo Larraquy", "ARG-004", 25)
				);
	}
	
	public static List<BookResponse> aBookResponseList() {
		return List.of(
					aBookResponse(),
					new BookResponse(2L, "Galimberti", "Marcelo Larraquy", "ARG-004", 25, 15, false)
				);
	}
	
	public static List<Book> searchResultList() {
		return List.of(
					new Book(1L, "Lo que América le debe a España", "Marcelo Gullo", "ARG-001", 10)
				);
	}
	
	public static List<BookResponse> searchResponseList() {
		return List.of(
					new BookResponse(1L, "Lo que América le debe a España", "Marcelo Gullo", "ARG-001", 10, 10, false)
				);
	}
}
