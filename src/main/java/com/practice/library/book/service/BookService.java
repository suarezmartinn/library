package com.practice.library.book.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.practice.library.book.domain.Book;
import com.practice.library.book.dto.BookMapper;
import com.practice.library.book.dto.UpdateBookRequest;
import com.practice.library.book.repository.BookRepository;
import com.practice.library.loan.domain.LoanStatus;
import com.practice.library.loan.repository.LoanRepository;
import com.practice.library.common.exception.BusinessRuleException;
import com.practice.library.common.exception.ResourceNotFoundException;

@Service
public class BookService {
	
	private final BookRepository bookRepository;
	private final BookMapper bookMapper;
	private final LoanRepository loanRepository;
	
	public BookService(BookRepository bookRepository, BookMapper bookMapper, LoanRepository loanRepository) {
		this.bookRepository = bookRepository;
		this.bookMapper = bookMapper;
		this.loanRepository = loanRepository;
	}
	
	public Book create(Book newBook) {
		
		assertIsbnAvailable(newBook.getIsbn());
		
		return bookRepository.save(newBook);
	}
	
	public Book update(long id, UpdateBookRequest request) {
		
		Book bookInDb = get(id);
		if(request.totalCopies() < (bookInDb.getTotalCopies() - bookInDb.getAvailableCopies()))
			throw new BusinessRuleException("La cantidad total de ejemplares no puede ser menor a la actualmente prestada.");
		if(bookInDb.getIsbn() != request.isbn())
			assertIsbnAvailable(request.isbn());

		bookMapper.updateBook(bookInDb, request);

		return bookRepository.save(bookInDb);
	}
	
	public Book get(long id) {
		
		Book bookInDb = findOrThrow(id);
		if(bookInDb.isDeleted())
			throw new BusinessRuleException("El libro se encuentra dado de baja de nuestro catálogo.");
		
		return bookInDb;
	}
	
	public List<Book> search(String title, String author) {
		
		return bookRepository.findByTitleContainingIgnoreCaseAndAuthorContainingIgnoreCaseAndDeletedFalse(
				title == null ? "" : title.trim(),
				author == null ? "" : author.trim());
	}
	
	public List<Book> getAll() {
		return bookRepository.findByDeletedFalse();
	}
	
	public void delete(long id) {
		
		Book bookInDb = get(id);
		if(loanRepository.existsByBookAndStatusIn(bookInDb, LoanStatus.UNRETURNED))
			throw new BusinessRuleException("No se puede eliminar un libro con ejemplares a préstamo.");
		
		bookInDb.delete();

		bookRepository.save(bookInDb);
	}
	
	public Book recover(long id) {
		
		Book bookInDb = findOrThrow(id);
		if(!bookInDb.isDeleted())
			throw new BusinessRuleException("El libro está dado de alta.");
		
		bookInDb.undelete();
		
		return bookRepository.save(bookInDb);
	}
	
	public Book returnCopy(long id) {
		
		Book bookInDb = get(id);
		bookInDb.increaseAvailableCopies();
		
		return bookRepository.save(bookInDb);
	}
	
	public Book loanCopy(Book book) {
		
		if(!book.hasAvailableCopies())
			throw new BusinessRuleException("No tenemos copias disponibles para el libro solicitado.");
		
		book.decreaseAvailableCopies();
		return bookRepository.save(book);
	}
	
	private Book findOrThrow(long id) {
		return bookRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Libro inexistente."));
	}
	
	private void assertIsbnAvailable(String isbn) {
		if(bookRepository.existsByIsbn(isbn))
			throw new BusinessRuleException("Ya existe un libro con el código ISBN informado.");
	}
}
