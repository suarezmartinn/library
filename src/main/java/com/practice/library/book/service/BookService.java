package com.practice.library.book.service;

import java.util.HashSet;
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
		
		if(bookRepository.existsByIsbn(newBook.getIsbn()))
			throw new BusinessRuleException("Ya existe un libro con el código ISBN informado.");
		
		return bookRepository.save(newBook);
	}
	
	public Book update(Long id, UpdateBookRequest request) {
		
		Book bookInDb = bookRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Libro inexistente."));
		if(request.totalCopies() < (bookInDb.getTotalCopies() - bookInDb.getAvailableCopies()))
			throw new BusinessRuleException("La cantidad total de ejemplares no puede ser menor a la actualmente prestada.");

		bookMapper.updateBook(bookInDb, request);

		return bookRepository.save(bookInDb);
	}
	
	public Book get(Long id) {
		
		return bookRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Libro inexistente."));
	}
	
	public List<Book> getAll() {
		return bookRepository.findAll();
	}
	
	public void delete (Long id) {
		
		Book bookInDb = bookRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Libro inexistente."));
		if(loanRepository.existsByBookAndStatusIn(bookInDb, LoanStatus.UNRETURNED))
			throw new BusinessRuleException("No se puede eliminar un libro con ejemplares a préstamo.");

		bookRepository.delete(bookInDb);
	}
	
	public Book returnCopy(Long id) {
		
		Book bookInDb = bookRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Libro inexistente."));
		bookInDb.increaseAvailableCopies();
		
		return bookRepository.save(bookInDb);
	}
	
	public Book loanCopy(Book book) {
		
		if(!book.hasAvailableCopies())
			throw new BusinessRuleException("No tenemos copias disponibles para el libro solicitado.");
		
		book.decreaseAvailableCopies();
		return bookRepository.save(book);
	}
}
