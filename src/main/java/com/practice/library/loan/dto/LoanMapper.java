package com.practice.library.loan.dto;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Component;

import com.practice.library.loan.domain.Loan;

@Component
public class LoanMapper {
	public Loan toEntity(CreateLoanRequest request) {
		Loan loan = new Loan();
		loan.setLoanDate(request.loanDate() != null ? request.loanDate() : LocalDate.now());
		loan.setExpectedReturnDate(request.expectedReturnDate());
		loan.setActualReturnDate(request.actualReturnDate());
		
		return loan;
	}
	
	public LoanResponse toResponse(Loan loan) {
		return new LoanResponse(
				loan.getId(),
				loan.getLoanDate(),
				loan.getExpectedReturnDate(),
				loan.getActualReturnDate(),
				loan.getStatus(),
				loan.getMember().getId(),
				loan.getBook().getId());
	}
	
	public List<LoanResponse> toListResponse(List<Loan> loans) {
		
		return loans.stream().map(this::toResponse).toList();
	}
}
