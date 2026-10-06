package com.practice.library.book.service;

import java.util.List;

import com.practice.library.book.domain.Book;
import com.practice.library.book.dto.BookMapper;
import com.practice.library.book.dto.UpdateBookRequest;
import com.practice.library.book.repository.BookRepository;
import com.practice.library.common.exception.BusinessRuleException;
import com.practice.library.common.exception.ResourceNotFoundException;
import com.practice.library.loan.service.LoanService;

public class BookService {
	
	private final BookRepository bookRepository;
	private final BookMapper bookMapper;
	private final LoanService loanService;
	
	public BookService(BookRepository bookRepository, BookMapper bookMapper, LoanService loanService) {
		this.bookRepository = bookRepository;
		this.bookMapper = bookMapper;
		this.loanService = loanService;
	}

	public Boolean hasAvailableCopies(Book book) {
		return book.hasAvailableCopies();
	}
	
	public void increaseAvailableCopies(Book book) {
		book.increaseAvailableCopies();
	}
	
	public void decreaseAvailableCopies(Book book) {
		book.decreaseAvailableCopies();
	}
	
	public Book create(Book newBook)
			throws BusinessRuleException {
		
		if(bookRepository.existsByIsbn(newBook.getIsbn()))
			throw new BusinessRuleException("Ya existe un libro con el código ISBN informado.");
		
		return bookRepository.save(newBook);
	}
	
	public Book update(Long id, UpdateBookRequest request)
			throws ResourceNotFoundException, BusinessRuleException {
		
		Book bookInDb = bookRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Libro inexistente."));
		if(request.totalCopies() < (bookInDb.getTotalCopies() - bookInDb.getAvailableCopies()))
			throw new BusinessRuleException("La cantidad total de ejemplares no puede ser menor a la actualmente prestada.");
		if(request.totalCopies() < bookInDb.getTotalCopies())
			bookInDb.setAvailableCopies(request.totalCopies());
		if(request.totalCopies() > bookInDb.getTotalCopies())
			bookInDb.setAvailableCopies(request.totalCopies() - bookInDb.getTotalCopies() + bookInDb.getAvailableCopies());		
		
		bookMapper.updateBook(bookInDb, request);
		return bookRepository.save(bookInDb);
	}
	
	public Book get(Long id)
			throws ResourceNotFoundException {
		
		return bookRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Libro inexistente."));
	}
	
	public List<Book> getAll() {
		return bookRepository.findAll();
	}
	
	public void delete (Long id)
			throws ResourceNotFoundException, BusinessRuleException {
		
		Book bookInDb = bookRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Libro inexistente."));
		if(loanService.hasActiveLoans(bookInDb))
			throw new BusinessRuleException("No se puede eliminar un libro con ejemplares a préstamo.");

		bookRepository.delete(bookInDb);
	}
	
	public Book returnCopy(Long id)
			throws ResourceNotFoundException {
		
		Book bookInDb = bookRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Libro inexistente."));
		bookInDb.increaseAvailableCopies();
		
		return bookRepository.save(bookInDb);
	}
	
	public Book loanCopy(Book book)
			throws BusinessRuleException {
		
		if(!book.hasAvailableCopies())
			throw new BusinessRuleException("No tenemos copias disponibles para el libro solicitado.");
		
		book.decreaseAvailableCopies();
		return bookRepository.save(book);
	}
}
