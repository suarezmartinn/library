package com.practice.library.loan.service;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.practice.library.book.domain.Book;
import com.practice.library.book.service.BookService;
import com.practice.library.common.exception.BusinessRuleException;
import com.practice.library.common.exception.ResourceNotFoundException;
import com.practice.library.loan.domain.Loan;
import com.practice.library.loan.domain.LoanStatus;
import com.practice.library.loan.dto.CreateLoanRequest;
import com.practice.library.loan.dto.LoanMapper;
import com.practice.library.loan.repository.LoanRepository;
import com.practice.library.member.domain.Member;
import com.practice.library.member.service.MemberService;

@Service
@Transactional(readOnly = true)
public class LoanService {

	private static final Logger logger = LoggerFactory.getLogger(LoanService.class);
	
	private final LoanRepository loanRepository;
	private final LoanMapper loanMapper;
	private final BookService bookService;
	private final MemberService memberService;
	
	public LoanService(LoanRepository loanRepository, LoanMapper loanMapper, BookService bookService, 
			MemberService memberService) {
		
		this.loanRepository = loanRepository;
		this.loanMapper = loanMapper;
		this.bookService = bookService;
		this.memberService = memberService;
	}
	
	@Transactional
	public Loan markAsReturned(long id) {
		
		Loan loan = loanRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("loan.not.exists", null));
		if(loan.getStatus() == LoanStatus.RETURNED)
			throw new BusinessRuleException("loan.already.returned", null);
		
		bookService.returnCopy(loan.getBook().getId());
		loan.markAsReturned();
		loan.setActualReturnDate(LocalDate.now());
		
		return loanRepository.save(loan);
	}

	@Transactional
	public Loan create(CreateLoanRequest request) {
		
		Book book = bookService.get(request.bookId());
		Member member = memberService.get(request.memberId());		
		Loan loan = loanMapper.toEntity(request);
		
		if(loan.getExpectedReturnDate().isBefore(loan.getLoanDate()))
			throw new BusinessRuleException("loan.invalid.date", List.of("esperada"));
		if(loan.getActualReturnDate() != null && loan.getActualReturnDate().isBefore(loan.getLoanDate()))
			throw new BusinessRuleException("loan.invalid.date", List.of("actual"));
		
		boolean returned = loan.getActualReturnDate() != null;
		
		if (!returned && !member.isActive())
		    throw new BusinessRuleException("member.not.active", null);

		if (returned) {
		    loan.markAsReturned();
		} else {
		    if (loan.getExpectedReturnDate().isBefore(LocalDate.now()))
		        loan.markAsOverdue();
		    else
		        loan.markAsActive();
		    
		    book = bookService.loanCopy(book);
		}
		
		loan.setMember(member);
		loan.setBook(book);

		return loanRepository.save(loan);
	}
	
	public Loan get(long id) {
		return loanRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("loan.not.exists", null));
	}
	
	public List<Loan> getAll() {
		return loanRepository.findAll();
	}
	
	public List<Loan> getOverdue() {
		return loanRepository.findByStatus(LoanStatus.OVERDUE);
	}
	
	public List<Loan> getByMember(long memberId) {

		Member member = memberService.get(memberId);
		return loanRepository.findByMember(member);
	}
	
	@Transactional
	public void checkOverdue() {
		
		List<Loan> loansToUpdate = loanRepository.findByStatusAndExpectedReturnDateBefore(LoanStatus.ACTIVE, LocalDate.now());		
		for (Loan loan : loansToUpdate)
			loan.markAsOverdue();		
		loanRepository.saveAll(loansToUpdate);
		
		logger.info("{loan.changed.status}", loansToUpdate.size());
	}
}
