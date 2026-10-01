package com.practice.library.loan.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.practice.library.common.exception.BusinessRuleException;
import com.practice.library.common.exception.ResourceNotFoundException;
import com.practice.library.loan.domain.Loan;
import com.practice.library.loan.dto.LoanMapper;
import com.practice.library.loan.dto.CreateLoanRequest;
import com.practice.library.loan.dto.LoanResponse;
import com.practice.library.loan.dto.ReturnLoanRequest;
import com.practice.library.loan.service.LoanService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/loans")
public class LoanController {

	private final LoanService loanService;
	private final LoanMapper loanMapper;
	
	public LoanController(LoanService loanService, LoanMapper loanMapper) {
		this.loanService = loanService;
		this.loanMapper = loanMapper;
	}
	
	@PostMapping("/newLoan")
	public LoanResponse create(@Valid @RequestBody CreateLoanRequest request)
			throws BusinessRuleException, ResourceNotFoundException {
		
		Loan loan = loanMapper.toEntity(request);
		Loan saved = loanService.create(loan);
		
		return loanMapper.toResponse(saved);
	}
		
	@PostMapping("/return")
	public LoanResponse markAsReturned(@Valid @RequestBody ReturnLoanRequest request)
			throws ResourceNotFoundException, BusinessRuleException {
		
		return loanMapper.toResponse(loanService.markAsReturned(request.id()));
	}
	
	@GetMapping("/getOverdue")
	public List<Loan> getOverdueLoans() {
		
		return loanService.getOverdueLoans();
	}
	
	@GetMapping("/getLoansRecordByMember")
	public List<Loan> getLoansRecordByMember(Long memberId)
			throws ResourceNotFoundException {
		
		return loanService.getLoansRecordByMember(memberId);
	}
}
