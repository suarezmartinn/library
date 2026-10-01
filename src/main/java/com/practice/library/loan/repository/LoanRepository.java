package com.practice.library.loan.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practice.library.book.domain.Book;
import com.practice.library.loan.domain.Loan;
import com.practice.library.loan.domain.LoanStatus;
import com.practice.library.member.domain.Member;

public interface LoanRepository extends JpaRepository<Loan, Long> {
	
	boolean existsByBookAndStatus(Book book, LoanStatus status);
	
	boolean existsByMemberAndStatus(Member member, LoanStatus status);
	
	List<Loan> findByMember(Member member);
	
	List<Loan> findByStatus(LoanStatus status);
	
	List<Loan> findByStatusAndExpectedReturnDateBefore(LoanStatus status, LocalDate date);
}
