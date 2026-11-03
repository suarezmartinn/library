package com.practice.library.loan.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.practice.library.loan.domain.Loan;
import com.practice.library.loan.dto.CreateLoanRequest;
import com.practice.library.loan.dto.LoanMapper;
import com.practice.library.loan.dto.LoanResponse;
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
	
	@PostMapping
	public ResponseEntity<LoanResponse> create(@Valid @RequestBody CreateLoanRequest request) {

		Loan saved = loanService.create(request);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(loanMapper.toResponse(saved));
	}

	@PostMapping("/{id}/return")
	public ResponseEntity<LoanResponse> markAsReturned(@PathVariable long id) {
		
		Loan returned = loanService.markAsReturned(id);
		
		return ResponseEntity.ok(loanMapper.toResponse(returned));
	}
	
	@GetMapping("/overdue")
	public ResponseEntity<List<LoanResponse>> getOverdueLoans() {
		
		return ResponseEntity.ok(loanMapper.toListResponse(loanService.getOverdueLoans()));
	}
	
	@GetMapping
	public ResponseEntity<List<LoanResponse>> getLoansByMember(@RequestParam long memberId) {
		
		return ResponseEntity.ok(loanMapper.toListResponse(loanService.getLoansByMember(memberId)));
	}
}
