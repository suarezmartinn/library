package com.practice.library.book.controller;

import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.practice.library.book.domain.Book;
import com.practice.library.book.dto.BookMapper;
import com.practice.library.book.dto.BookResponse;
import com.practice.library.book.dto.CreateBookRequest;
import com.practice.library.book.dto.UpdateBookRequest;
import com.practice.library.book.service.BookService;
import com.practice.library.support.BookMother;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(BookController.class)
public class BookControllerTest {

	@Autowired
	MockMvc mockMvc;
	@Autowired
	ObjectMapper objectMapper;
	@MockitoBean
	BookService bookService;
	@MockitoBean
	BookMapper bookMapper;
	
	@Test
	public void createBook_returns201_withCreatedBook() throws Exception {
		
		CreateBookRequest request = BookMother.aCreateBookRequest();
		Book book = BookMother.aBook();
		BookResponse response = BookMother.aBookResponse(); 
		
		Mockito.when(bookMapper.toEntity(request)).thenReturn(book);
		Mockito.when(bookService.create(book)).thenReturn(book);
		Mockito.when(bookMapper.toResponse(book)).thenReturn(response);
		
		mockMvc.perform(MockMvcRequestBuilders.post("/books")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsBytes(request)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.title").value("Facundo"))
			.andExpect(jsonPath("$.author").value("Domingo Faustino Sarmiento"));
	}
	
	@Test
	public void updateBook_returns200_withUpdatedBook() throws Exception {
		
		Book bookToUpdate = BookMother.aBook();
		UpdateBookRequest request = new UpdateBookRequest("Facundo - Segunda edición", 
				"Domingo Faustino Sarmiento", "ARG-003", 5);
		BookResponse response = new BookResponse(1L, "Facundo - Segunda edición",
				"Domingo Faustino Sarmiento", "ARG-003", 5, 5);
		
		Mockito.when(bookService.update(1L, request)).thenReturn(bookToUpdate);
		Mockito.when(bookMapper.toResponse(bookToUpdate)).thenReturn(response);
		
		mockMvc.perform(MockMvcRequestBuilders.put("/books/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsBytes(request)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.title").value("Facundo - Segunda edición"))
			.andExpect(jsonPath("$.author").value("Domingo Faustino Sarmiento"))
			.andExpect(jsonPath("$.availableCopies").value(5));
		
		verify(bookService).update(1L, request);
	}
	
	@Test
	public void getBook_returns200_withBook() throws Exception {
		
		Book book = BookMother.aBook();
		BookResponse bookResponse = BookMother.aBookResponse();
		
		Mockito.when(bookService.get(1L)).thenReturn(book);
		Mockito.when(bookMapper.toResponse(book)).thenReturn(bookResponse);
		
		mockMvc.perform(MockMvcRequestBuilders.get("/books/1").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.title").value("Facundo"))
			.andExpect(jsonPath("$.author").value("Domingo Faustino Sarmiento"));
	}
	
	@Test
	public void getAllBooks_returns200_withListOfBooks() throws Exception {
		
		List<Book> books = BookMother.aBookList();
		List<BookResponse> bookResponses = BookMother.aBookResponseList();
		
		Mockito.when(bookService.getAll()).thenReturn(books);
		Mockito.when(bookMapper.toListResponse(books)).thenReturn(bookResponses);
		
		mockMvc.perform(MockMvcRequestBuilders.get("/books").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(2)))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].title").value("Facundo"))			
			.andExpect(jsonPath("$[0].author").value("Domingo Faustino Sarmiento"))
			.andExpect(jsonPath("$[0].totalCopies").value(20))
			.andExpect(jsonPath("$[0].availableCopies").value(20))
			.andExpect(jsonPath("$[1].id").value(2))
			.andExpect(jsonPath("$[1].title").value("Galimberti"))			
			.andExpect(jsonPath("$[1].author").value("Marcelo Larraquy"))
			.andExpect(jsonPath("$[1].totalCopies").value(25))
			.andExpect(jsonPath("$[1].availableCopies").value(15));
	}
	
	@Test
	public void getAllBooks_withNoBooksInDb_returns200_withEmptyList() throws Exception {
		
		Mockito.when(bookService.getAll()).thenReturn(Collections.emptyList());
		Mockito.when(bookMapper.toListResponse(Collections.emptyList())).thenReturn(Collections.emptyList());
		
		mockMvc.perform(MockMvcRequestBuilders.get("/books").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(0)));
	}
	
	@Test
	public void deleteBook_returns204() throws Exception {

	    mockMvc.perform(MockMvcRequestBuilders.delete("/books/1"))
        .andExpect(status().isNoContent());

	    verify(bookService).delete(1L);
	}
	
	@Test
	public void recoverDeletedBook_returns200_WithBook() throws Exception {
		
		Book book = BookMother.aBook();
		BookResponse bookResponse = BookMother.aBookResponse();
		
		Mockito.when(bookService.recover(1L)).thenReturn(book);
		Mockito.when(bookMapper.toResponse(book)).thenReturn(bookResponse);
		
		mockMvc.perform(MockMvcRequestBuilders.post("/books/1/recover")
				.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id", is(1)))
			.andExpect(jsonPath("$.isbn", is("ARG-003")));
		
		verify(bookService).recover(1L);
	}
	
	@Test
	public void searchExistingBook_byAuthorAndTitle_returns200_withFoundBook() throws Exception {
		
		List<Book> searchResult = BookMother.searchResultList();
		List<BookResponse> searchResponse = BookMother.searchResponseList();
		Mockito.when(bookService.search("America", "Marcelo")).thenReturn(searchResult);
		Mockito.when(bookMapper.toListResponse(searchResult)).thenReturn(searchResponse);

		mockMvc.perform(MockMvcRequestBuilders.get("/books/search")
				.param("title", "America")
				.param("author", "Marcelo")
				.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].title").value("Lo que América le debe a España"))
			.andExpect(jsonPath("$[0].author").value("Marcelo Gullo"));
		
		verify(bookService).search("America", "Marcelo");
	}
	
	@Test
	public void searchExistingBook_byAuthor_returns200_withFoundBook() throws Exception {
		
		List<Book> searchResult = BookMother.searchResultList();
		List<BookResponse> searchResponse = BookMother.searchResponseList();
		Mockito.when(bookService.search(null, "Marcelo")).thenReturn(searchResult);
		Mockito.when(bookMapper.toListResponse(searchResult)).thenReturn(searchResponse);

		mockMvc.perform(MockMvcRequestBuilders.get("/books/search")
				.param("author", "Marcelo")
				.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].title").value("Lo que América le debe a España"))
			.andExpect(jsonPath("$[0].author").value("Marcelo Gullo"));
		
		verify(bookService).search(null, "Marcelo");
	}
	
	@Test
	public void searchExistingBook_byTitle_returns200_withFoundBook() throws Exception {
		
		List<Book> searchResult = BookMother.searchResultList();
		List<BookResponse> searchResponse = BookMother.searchResponseList();
		Mockito.when(bookService.search("America", null)).thenReturn(searchResult);
		Mockito.when(bookMapper.toListResponse(searchResult)).thenReturn(searchResponse);

		mockMvc.perform(MockMvcRequestBuilders.get("/books/search")
				.param("title", "America")
				.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].title").value("Lo que América le debe a España"))
			.andExpect(jsonPath("$[0].author").value("Marcelo Gullo"));
		
		verify(bookService).search("America", null);
	}
	
	@Test
	public void searchBook_withoutParams_returns200_withAllBooks() throws Exception {
		
		List<Book> searchResult = BookMother.aBookList();
		List<BookResponse> searchResponse = BookMother.aBookResponseList();
		
		Mockito.when(bookService.search(null, null)).thenReturn(searchResult);
		Mockito.when(bookMapper.toListResponse(searchResult)).thenReturn(searchResponse);
		
		mockMvc.perform(MockMvcRequestBuilders.get("/books/search")
				.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(2)))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].title").value("Facundo"))
			.andExpect(jsonPath("$[0].author").value("Domingo Faustino Sarmiento"))
			.andExpect(jsonPath("$[1].id").value(2))
			.andExpect(jsonPath("$[1].title").value("Galimberti"))
			.andExpect(jsonPath("$[1].author").value("Marcelo Larraquy"));
		
		verify(bookService).search(null, null);
	}
	
	@Test
	public void createBook_withoutIsbnAndNegativeCopies_returns400() throws Exception {
		
		mockMvc.perform(MockMvcRequestBuilders.post("/books")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\": \"Libro sin ISBN\", \"author\": \"Martin\", \"totalCopies\": -5}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("isbn", "totalCopies")))
			.andExpect(jsonPath("$.errors[?(@.field == 'isbn')].message").value("El codigo ISBN es obligatorio."));
		
		verifyNoInteractions(bookService);
	}
	
	@Test
	public void updateBook_withoutAuthorAndNegativeCopies_returns400() throws Exception {
		
		mockMvc.perform(MockMvcRequestBuilders.put("/books/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\": \"Libro sin autor.\", \"author\": \"\", \"isbn\": \"ARG-001\", \"totalCopies\": -5}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[?(@.field == 'author')].message").value("El autor es obligatorio."))
			.andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("author", "totalCopies")));
		
		verifyNoInteractions(bookService);
	}
}
