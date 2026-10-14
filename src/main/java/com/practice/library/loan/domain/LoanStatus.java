package com.practice.library.loan.domain;

import java.util.EnumSet;

public enum LoanStatus {
	ACTIVE,
	RETURNED,
	OVERDUE;
	
	public static final EnumSet<LoanStatus> UNRETURNED = EnumSet.of(ACTIVE, OVERDUE);
}

