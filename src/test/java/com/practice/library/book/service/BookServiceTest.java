package com.practice.library.book.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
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
	
	private Book toUpdate;
	
	@Nested
	class Create {
	
		@Test
		public void savesAndReturnsBook() {
			
			Book toSave = BookMother.aBook();
			Book saved = BookMother.aBook();
			
			when(bookRepository.existsByIsbn(toSave.getIsbn())).thenReturn(false);
			when(bookRepository.save(toSave)).thenReturn(saved);
			
			Book result = bookService.create(toSave);
			assertSame(saved, result);
			verify(bookRepository).save(toSave);
		}
		
		@Test
		public void withExistingIsbn_throwsBusinessRuleException() {
			
			Book bookWithExistingIsbn = BookMother.aBook();
			
			when(bookRepository.existsByIsbn(bookWithExistingIsbn.getIsbn())).thenReturn(true);
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> bookService.create(bookWithExistingIsbn));
			
			assertEquals("book.already.exists", exception.getCode());
			verify(bookRepository, never()).save(any());
		}
	}
	
	@Nested
	class Update {
		
		@BeforeEach
		void setUp() {
			toUpdate = BookMother.aBook();
			toUpdate.setAvailableCopies(20);
		}
		
		@Test
		public void withSameIsbnPaddedWithSpaces_skipsAvailabilityCheck_andSavesBook() {

			UpdateBookRequest request = new UpdateBookRequest("Facundo", "Domingo Faustino Sarmiento", "  ARG-003 ", 3);
			Book updated = new Book(1L, "Facundo", "Domingo Faustino Sarmiento", "ARG-003", 3);
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(toUpdate));
			when(bookRepository.save(toUpdate)).thenReturn(updated);
			
			Book result = bookService.update(1L, request);
			assertSame(updated, result);
			verify(bookRepository, never()).existsByIsbn(any());
			verify(bookMapper).updateBook(toUpdate, request);
			verify(bookRepository).save(toUpdate);
		}
		
		@Test
		public void withNotExistingIsbnPaddedWithSpaces_checksAvailability_andSavesBook() {

			UpdateBookRequest request = new UpdateBookRequest("Facundo", "Domingo Faustino Sarmiento", "  ARG-003b ", 3);
			Book updated = new Book(1L, "Facundo", "Domingo Faustino Sarmiento", "ARG-003b", 3);
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(toUpdate));
			when(bookRepository.save(toUpdate)).thenReturn(updated);
			
			Book result = bookService.update(1L, request);
			assertSame(updated, result);
			verify(bookRepository).existsByIsbn("ARG-003b");
			verify(bookMapper).updateBook(toUpdate, request);
			verify(bookRepository).save(toUpdate);
		}
		
		@Test
		public void withNewTotalCopiesEqualToLoanedCopies_savesAndReturnsBook() {
			
			toUpdate.setAvailableCopies(17);
			Book updated = new Book(1L, "Facundo", "Sarmiento", "ARG-003", 3);
			UpdateBookRequest request = new UpdateBookRequest("Facundo", "Domingo Faustino Sarmiento", "ARG-003", 3);
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(toUpdate));
			when(bookRepository.save(toUpdate)).thenReturn(updated);
			
			Book result = bookService.update(1L, request);
			assertSame(updated, result);
			verify(bookMapper).updateBook(toUpdate, request);
			verify(bookRepository).save(toUpdate);
		}
		
		@Test
		public void modifyingIsbnWithExistingOne_throwsBusinessRuleException() {

			UpdateBookRequest request = BookMother.anUpdateBookRequest();
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(toUpdate));
			when(bookRepository.existsByIsbn(request.isbn())).thenReturn(true);
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> bookService.update(1L, request));
			
			assertEquals("book.already.exists", exception.getCode());
			verify(bookMapper, never()).updateBook(any(), any());
			verify(bookRepository, never()).save(any());
		}
		
		@Test
		public void withTotalCopiesJustBelowLoanedCopies_throwsBusinessRuleException() {

			toUpdate.setAvailableCopies(5);
			UpdateBookRequest request = new UpdateBookRequest("Facundo", "Domingo Faustino Sarmiento", "ARG-003", 14);
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(toUpdate));
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> bookService.update(1L, request));
			
			assertEquals("book.copies.notvalid", exception.getCode());
			verify(bookMapper, never()).updateBook(any(), any());
			verify(bookRepository, never()).save(any());
		}
		
		@Test
		public void deletedBook_throwsBusinessRuleException() {

			toUpdate.delete();
			UpdateBookRequest request = BookMother.anUpdateBookRequest();
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(toUpdate));
			
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> bookService.update(1L, request));
			
			assertEquals("book.deleted", exception.getCode());
			verify(bookMapper, never()).updateBook(any(), any());
			verify(bookRepository, never()).save(any());
		}
	}
	
	@Nested
	class Get {
		
		@Test
		public void withNonExistingId_throwsResourceNotFoundException() {
			
			when(bookRepository.findById(1L)).thenReturn(Optional.empty());
			ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
					() -> bookService.get(1L));
			
			assertEquals("book.not.exists", exception.getCode());
		}
		
		@Test
		public void deletedBook_throwsBusinessRuleException() {
			
			Book book = BookMother.aBook();
			book.delete();
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> bookService.get(1L));
			
			assertEquals("book.deleted", exception.getCode());
		}
	}
	
	@Nested
	class GetAll {
		
		@Test
		public void usesFindByDeletedFalse_andReturnsListOfBook() {
			
			List<Book> aBookList = BookMother.aBookList();
			
			when(bookRepository.findByDeletedFalse()).thenReturn(aBookList);
			
			List<Book> result = bookService.getAll();
			assertSame(aBookList, result);
			
			/**		
			 * Redundantes, ya que si el service llama a findAll() en lugar de findByDeletedFalse() devuelve una lista vacía
			 * y rompe el assertSame.
			 * verify(bookRepository).findByDeletedFalse();
			 * verify(bookRepository, never()).findAll();
			*/
		}
	}
	
	@Nested
	class Delete {
		
		@Test
		public void setsDeletedFlagTrue_andReturnsSavedBook() {
			
			Book toDelete = BookMother.aBook();
			Book deleted = BookMother.aBook();
			deleted.delete();
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(toDelete));
			when(bookRepository.save(toDelete)).thenReturn(deleted);
			
			Book result = bookService.delete(1L);
			assertEquals(toDelete.isDeleted(), true);
			assertSame(deleted, result);
			verify(bookRepository).save(toDelete);
		}
		
		@Test
		public void withActiveLoans_throwsBusinessRuleException() {
			
			Book book = BookMother.aBook();
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
			when(loanRepository.existsByBookAndStatusIn(book, LoanStatus.UNRETURNED)).thenReturn(true);
			
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> bookService.delete(1L));
			
			assertEquals("book.has.loaned.copies", exception.getCode());
			verify(bookRepository, never()).save(any());
		}
		
		@Test
		public void alreadyDeletedBook_throwsBusinessRuleException() {
			
			Book book = BookMother.aBook();
			book.delete();
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
			
			BusinessRuleException exception = assertThrows(BusinessRuleException.class, 
					() -> bookService.delete(1L));
			
			assertEquals("book.deleted", exception.getCode());
			verify(bookRepository, never()).save(any());
		}
	}
	
	@Nested
	class Recover {
		
		@Test
		public void setsDeletedFlagFalse_andReturnsSavedBook() {
			Book deleted = BookMother.aBook();
			deleted.delete();
			Book recovered = BookMother.aBook();
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(deleted));
			when(bookRepository.save(deleted)).thenReturn(recovered);
			
			Book result = bookService.recover(1L);
			assertEquals(deleted.isDeleted(), false);
			assertSame(recovered, result);
			verify(bookRepository).save(deleted);
		}
		
		@Test
		public void notDeletedBook_throwsBusinessRuleException() {
			
			Book book = BookMother.aBook();
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
			
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> bookService.recover(1L));
			
			assertEquals("book.not.deleted", exception.getCode());
			verify(bookRepository, never()).save(any());
		}
	}
	
	@Nested
	class LoanCopy {
		
		@Test
		public void decreasesAvailableCopies_andReturnsSavedBook() {
			
			Book toLoan = BookMother.aBook();
			toLoan.setAvailableCopies(1);
			Book loaned = BookMother.aBook();
			loaned.setAvailableCopies(0);
			
			when(bookRepository.save(toLoan)).thenReturn(loaned);
			
			Book result = bookService.loanCopy(toLoan);
			assertSame(loaned, result);
			assertEquals(toLoan.getAvailableCopies(), 0);
			verify(bookRepository).save(toLoan);
		}
		
		@Test
		public void withNoAvailableCopies_throwsBusinessRuleException() {
			
			Book toLoan = BookMother.aBook();
			toLoan.setAvailableCopies(0);
			
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> bookService.loanCopy(toLoan));
			
			assertEquals("book.no.copies.available", exception.getCode());
			verify(bookRepository, never()).save(any());
		}
	}
	
	class ReturnCopy {
		
		@Test
		public void increasesAvailableCopies_andReturnsSavedBook() {
			
			Book toReturn = BookMother.aBook();
			toReturn.setAvailableCopies(0);
			Book returned = BookMother.aBook();
			returned.setAvailableCopies(1);
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(toReturn));
			when(bookRepository.save(toReturn)).thenReturn(returned);
			
			Book result = bookService.returnCopy(1L);
			assertSame(returned, result);
			assertEquals(toReturn.getAvailableCopies(), 1);
			verify(bookRepository).save(toReturn);
		}
		
		@Test
		public void withAllCopiesAlreadyReturned_throwsBusinessRuleException() {
			
			Book book = BookMother.aBook();
			book.setAvailableCopies(20);
			
			when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
			
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> bookService.returnCopy(1L));
			
			assertEquals("book.all.copies.returned", exception.getCode());
			verify(bookRepository, never()).save(any());
		}
	}
	
	@Nested
	class Search {
		
		@Test
		public void byTitle_returnsListOfBooks() {
			
			List<Book> searchResult = BookMother.searchResultList();
			
			when(bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCaseAndDeletedFalse("Lo que América", ""))
				.thenReturn(searchResult);
			
			List<Book> results = bookService.search(" Lo que América ", null);
			assertSame(searchResult, results);
		}
		
		@Test
		public void byAuthor_returnsListOfBooks() {
			
			List<Book> searchResult = BookMother.searchResultList();
			
			when(bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCaseAndDeletedFalse("", "Marcelo"))
			.thenReturn(searchResult);
			
			List<Book> results = bookService.search(null, " Marcelo  ");
			assertSame(searchResult, results);
		}
		
		@Test
		public void withNullParameters_returnsListOfBooks() {
			
			List<Book> searchResult = BookMother.aBookList();
			
			when(bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCaseAndDeletedFalse("", ""))
				.thenReturn(searchResult);
			
			List<Book> results = bookService.search(null, null);
			assertSame(searchResult, results);
		}
		
		@Test
		public void withBlankSpaces_returnsListOfBooks() {
			
			List<Book> searchResult = BookMother.aBookList();
			
			when(bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCaseAndDeletedFalse("", ""))
				.thenReturn(searchResult);
			
			List<Book> results = bookService.search("    ", " ");
			assertSame(searchResult, results);
		}
	}
}
