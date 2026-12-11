package com.practice.library.book.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.practice.library.book.domain.Book;
import com.practice.library.book.dto.BookMapper;
import com.practice.library.book.dto.UpdateBookRequest;
import com.practice.library.book.repository.BookRepository;
import com.practice.library.common.exception.BusinessRuleException;
import com.practice.library.common.exception.ResourceNotFoundException;
import com.practice.library.loan.domain.LoanStatus;
import com.practice.library.loan.repository.LoanRepository;
import com.practice.library.support.BookMother;
import com.practice.library.support.MemberMother;

@ExtendWith(MockitoExtension.class)
public class BookServiceTest {

	@Mock
	BookRepository bookRepository;
	@Mock
	BookMapper bookMapper;
	@Mock
	LoanRepository loanRepository;
	
	@InjectMocks
	BookService bookService;
	
	@Test
	public void create_savesAndReturnsBook() {
		
		Book toSave = BookMother.aBook();
		Book saved = BookMother.aBook();
		
		when(bookRepository.existsByIsbn(toSave.getIsbn())).thenReturn(false);
		when(bookRepository.save(toSave)).thenReturn(saved);
		
		Book result = bookService.create(toSave);
		assertSame(saved, result);
		verify(bookRepository).save(toSave);
	}
	
	@Test
	public void create_withExistingIsbn_throwsBusinessRuleException() {
		
		Book bookWithExistingIsbn = BookMother.aBook();
		
		when(bookRepository.existsByIsbn(bookWithExistingIsbn.getIsbn())).thenReturn(true);
		BusinessRuleException exception = assertThrows(BusinessRuleException.class,
				() -> bookService.create(bookWithExistingIsbn));
		
		assertEquals("book.already.exists", exception.getCode());
		verify(bookRepository, never()).save(any());
	}
	
	@Test
	public void update_withNotExistingIsbn_savesAndReturnsBook() {
		
		Book toUpdate = BookMother.aBook();
		toUpdate.setAvailableCopies(20);
		Book updated = new Book(1L, "Facundo", "Domingo Faustino Sarmiento", "ARG-003b", 3);
		UpdateBookRequest request = BookMother.anUpdateBookRequest();
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(toUpdate));
		when(bookRepository.existsByIsbn(request.isbn())).thenReturn(false);
		when(bookRepository.save(toUpdate)).thenReturn(updated);
		
		Book result = bookService.update(1L, request);
		assertSame(updated, result);
		verify(bookMapper).updateBook(toUpdate, request);
		verify(bookRepository).save(toUpdate);
	}
	
	@Test
	public void update_withSameIsbn_savesAndReturnBook() {
		
		Book toUpdate = BookMother.aBook();
		toUpdate.setAvailableCopies(18);
		Book updated = new Book(1L, "Facundo", "Sarmiento", "ARG-003", 3);
		UpdateBookRequest request = new UpdateBookRequest("Facundo", "Sarmiento", "ARG-003", 3);
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(toUpdate));
		when(bookRepository.save(toUpdate)).thenReturn(updated);
		
		Book result = bookService.update(1L, request);
		assertSame(updated, result);
		verify(bookMapper).updateBook(toUpdate, request);
		verify(bookRepository).save(toUpdate);
	}
	
	@Test
	public void update_modifyingIsbnWithExistingOne_throwsBusinessRuleException() {
		
		Book book = BookMother.aBook();
		book.setAvailableCopies(20);
		UpdateBookRequest request = BookMother.anUpdateBookRequest();
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
		when(bookRepository.existsByIsbn(request.isbn())).thenReturn(true);
		BusinessRuleException exception = assertThrows(BusinessRuleException.class,
				() -> bookService.update(1L, request));
		
		assertEquals("book.already.exists", exception.getCode());
		verify(bookMapper, never()).updateBook(any(), any());
		verify(bookRepository, never()).save(any());
	}
	
	@Test
	public void update_withWrongTotalCopies_throwsBusinessRuleException() {
		
		Book book = BookMother.aBook();
		book.setAvailableCopies(5);
		UpdateBookRequest request = BookMother.anUpdateBookRequest();
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
		BusinessRuleException exception = assertThrows(BusinessRuleException.class,
				() -> bookService.update(1L, request));
		
		assertEquals("book.copies.notvalid", exception.getCode());
		verify(bookMapper, never()).updateBook(any(), any());
		verify(bookRepository, never()).save(any());
	}
	
	@Test
	public void update_deletedBook_throwsBusinessRuleException() {
		
		Book book = BookMother.aBook();
		book.setAvailableCopies(20);
		book.delete();
		UpdateBookRequest request = BookMother.anUpdateBookRequest();
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
		
		BusinessRuleException exception = assertThrows(BusinessRuleException.class,
				() -> bookService.update(1L, request));
		
		assertEquals("book.deleted", exception.getCode());
		verify(bookMapper, never()).updateBook(any(), any());
		verify(bookRepository, never()).save(any());
	}
	
	@Test
	public void get_withNonExistingId_throwsResourceNotFoundException() {
		
		when(bookRepository.findById(1L)).thenReturn(Optional.empty());
		ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
				() -> bookService.get(1L));
		
		assertEquals("book.not.exists", exception.getCode());
	}
	
	@Test
	public void get_deletedBook_throwsBusinessRuleException() {
		
		Book book = BookMother.aBook();
		book.delete();
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
		BusinessRuleException exception = assertThrows(BusinessRuleException.class,
				() -> bookService.get(1L));
		
		assertEquals("book.deleted", exception.getCode());
	}
	
	@Test
	public void delete_setsDeletedFlagTrue_andReturnsSavedBook() {
		
		Book toDelete = BookMother.aBook();
		Book deleted = BookMother.aBook();
		deleted.delete();
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(toDelete));
		when(bookRepository.save(toDelete)).thenReturn(deleted);
		
		Book result = bookService.delete(1L);
		assertSame(deleted, result);
		verify(bookRepository).save(toDelete);
	}
	
	@Test
	public void delete_withActiveLoans_throwsBusinessRuleException() {
		
		Book book = BookMother.aBook();
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
		when(loanRepository.existsByBookAndStatusIn(book, LoanStatus.UNRETURNED)).thenReturn(true);
		
		BusinessRuleException exception = assertThrows(BusinessRuleException.class,
				() -> bookService.delete(1L));
		
		assertEquals("book.has.loaned.copies", exception.getCode());
		verify(bookRepository, never()).save(any());
	}
	
	@Test
	public void delete_alreadyDeletedBook_throwsBusinessRuleException() {
		
		Book book = BookMother.aBook();
		book.delete();
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
		
		BusinessRuleException exception = assertThrows(BusinessRuleException.class, 
				() -> bookService.delete(1L));
		
		assertEquals("book.deleted", exception.getCode());
		verify(bookRepository, never()).save(any());
	}
	
	@Test
	public void recover_setsDeletedFlagFalse_andReturnsSavedBook() {
		Book deleted = BookMother.aBook();
		deleted.delete();
		Book recovered = BookMother.aBook();
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(deleted));
		when(bookRepository.save(deleted)).thenReturn(recovered);
		
		Book result = bookService.recover(1L);
		assertSame(recovered, result);
		verify(bookRepository).save(deleted);
	}
	
	@Test
	public void recover_notDeletedBook_throwsBusinessRuleException() {
		
		Book book = BookMother.aBook();
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
		
		BusinessRuleException exception = assertThrows(BusinessRuleException.class,
				() -> bookService.recover(1L));
		
		assertEquals("book.not.deleted", exception.getCode());
		verify(bookRepository, never()).save(any());
	}
	
	@Test
	public void loanBook_decreasesAvailableCopies_andReturnsSavedBook() {
		
		Book toLoan = BookMother.aBook();
		toLoan.setAvailableCopies(1);
		Book loaned = BookMother.aBook();
		loaned.setAvailableCopies(0);
		
		when(bookRepository.save(toLoan)).thenReturn(loaned);
		
		Book result = bookService.loanCopy(toLoan);
		assertSame(loaned, result);
		assertFalse(result.hasAvailableCopies());
		verify(bookRepository).save(toLoan);
	}
	
	@Test
	public void loanBook_withNoAvailableCopies_throwsBusinessRuleException() {
		
		Book toLoan = BookMother.aBook();
		toLoan.setAvailableCopies(0);
		
		BusinessRuleException exception = assertThrows(BusinessRuleException.class,
				() -> bookService.loanCopy(toLoan));
		
		assertEquals("book.no.copies.available", exception.getCode());
		verify(bookRepository, never()).save(any());
	}
	
	@Test
	public void returnCopy_increasesAvailableCopies_andReturnsSavedBook() {
		
		Book toReturn = BookMother.aBook();
		toReturn.setAvailableCopies(0);
		Book returned = BookMother.aBook();
		returned.setAvailableCopies(1);
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(toReturn));
		when(bookRepository.save(toReturn)).thenReturn(returned);
		
		Book result = bookService.returnCopy(1L);
		assertSame(returned, result);
		assertTrue(result.hasAvailableCopies());
		verify(bookRepository).save(toReturn);
	}
	
	@Test
	public void returnCopy_withAllCopiesAlreadyReturned_throwsBusinessRuleException() {
		
		Book book = BookMother.aBook();
		book.setAvailableCopies(20);
		
		when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
		
		BusinessRuleException exception = assertThrows(BusinessRuleException.class,
				() -> bookService.returnCopy(1L));
		
		assertEquals("book.all.copies.returned", exception.getCode());
		verify(bookRepository, never()).save(any());
	}
	
	@Test
	public void search_byTitle_returnsListOfBooks() {
		
		List<Book> searchResult = BookMother.searchResultList();
		
		when(bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCaseAndDeletedFalse("Lo que América", ""))
			.thenReturn(searchResult);
		
		List<Book> results = bookService.search(" Lo que América ", null);
		assertSame(searchResult, results);
	}
	
	@Test
	public void search_byAuthor_returnsListOfBooks() {
		
		List<Book> searchResult = BookMother.searchResultList();
		
		when(bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCaseAndDeletedFalse("", "Marcelo"))
		.thenReturn(searchResult);
		
		List<Book> results = bookService.search(null, " Marcelo  ");
		assertSame(searchResult, results);
	}
	
	@Test
	public void search_withNullParameters_returnsListOfBooks() {
		
		List<Book> searchResult = BookMother.aBookList();
		
		when(bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCaseAndDeletedFalse("", ""))
			.thenReturn(searchResult);
		
		List<Book> results = bookService.search(null, null);
		assertSame(searchResult, results);
	}
	
	@Test
	public void search_withBlankSpaces_returnsListOfBooks() {
		
		List<Book> searchResult = BookMother.aBookList();
		
		when(bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCaseAndDeletedFalse("", ""))
			.thenReturn(searchResult);
		
		List<Book> results = bookService.search("    ", " ");
		assertSame(searchResult, results);
	}
}
