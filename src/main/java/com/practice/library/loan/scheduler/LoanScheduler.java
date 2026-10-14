package com.practice.library.loan.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.practice.library.loan.service.LoanService;

@Component
public class LoanScheduler {

	private final LoanService loanService;
	
	public LoanScheduler(LoanService loanService) {
		this.loanService = loanService;
	}
	
	@Scheduled(cron = "0 0 5 * * *", zone = "America/Argentina/Buenos_Aires")
	public void checkOverdueLoans() {
		loanService.checkOverdueLoans();
	}
}
