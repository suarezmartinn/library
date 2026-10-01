package com.practice.library.loan.service;

import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.practice.library.book.domain.Book;
import com.practice.library.book.dto.BookMapper;
import com.practice.library.book.service.BookService;
import com.practice.library.common.exception.BusinessRuleException;
import com.practice.library.common.exception.ResourceNotFoundException;
import com.practice.library.loan.domain.Loan;
import com.practice.library.loan.domain.LoanStatus;
import com.practice.library.loan.repository.LoanRepository;
import com.practice.library.member.domain.Member;
import com.practice.library.member.service.MemberService;

import jakarta.transaction.Transactional;

public class LoanService {

	private static final Logger logger = LoggerFactory.getLogger(LoanService.class);
	private final LoanRepository loanRepository;
	private final BookService bookService;
	private final MemberService memberService;
	
	public LoanService(LoanRepository loanRepository, BookService bookService,
			BookMapper bookMapper, MemberService memberService) {
		
		this.loanRepository = loanRepository;
		this.bookService = bookService;
		this.memberService = memberService;
	}
	
	@Transactional
	public Loan markAsReturned(Long loanId)
			throws ResourceNotFoundException, BusinessRuleException {
		
		Loan loan = loanRepository.findById(loanId)
				.orElseThrow(() -> new ResourceNotFoundException("Préstamo inexistente."));
		if(loan.getStatus() == LoanStatus.RETURNED)
			throw new BusinessRuleException("El libro ya fue devuelto.");
		
		bookService.returnCopy(loan.getBook().getId());		
		loan.markAsReturned();
		
		return loanRepository.save(loan);
	}

	@Transactional
	public Loan create(Loan loan)
			throws BusinessRuleException, ResourceNotFoundException {
		
		Book book = bookService.get(loan.getBook().getId());
		Member member = memberService.get(loan.getMember().getId());		
		if(!memberService.isActive(member))
			throw new BusinessRuleException("Socio inactivo.");
		if(loan.getExpectedReturnDate().isBefore(loan.getLoanDate()))
			throw new BusinessRuleException("La fecha de devolución del préstamo no puede ser anterior a la fecha efectiva del mismo.");
		
		if(loan.getExpectedReturnDate().isBefore(LocalDate.now()))
			loan.setStatus(LoanStatus.OVERDUE);
		else if(loan.getActualReturnDate() != null && loan.getActualReturnDate().isBefore(loan.getExpectedReturnDate()))
			loan.setStatus(LoanStatus.RETURNED);
		else
			loan.setStatus(LoanStatus.ACTIVE);
		
		bookService.loanCopy(book);	
		loan.setBook(book);
		loan.setMember(member);
		
		return loanRepository.save(loan);
	}
	
	public List<Loan> getOverdueLoans() {
		return loanRepository.findByStatus(LoanStatus.OVERDUE);
	}
	
	public List<Loan> getLoansRecordByMember(Long memberId)
			throws ResourceNotFoundException {
		
		Member member = memberService.get(memberId);
		return loanRepository.findByMember(member);
	}
	
	public boolean hasActiveLoans(Member member) {
		
		return loanRepository.existsByMemberAndStatus(member, LoanStatus.ACTIVE);
	}
	
	public boolean hasActiveLoans(Book book) {
		
		return loanRepository.existsByBookAndStatus(book, LoanStatus.ACTIVE);
	}
	
	@Transactional
	public void checkOverdueLoans() {
		
		List<Loan> loansToUpdate = loanRepository.findByStatusAndExpectedReturnDateBefore(LoanStatus.ACTIVE, LocalDate.now());		
		for (Loan loan : loansToUpdate)
			loan.markAsOverdue();		
		loanRepository.saveAll(loansToUpdate);
		
		logger.info("Se actualizaron {} préstamos a estado OVERDUE", loansToUpdate.size());
	}
}
