package com.practice.library.loan.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoanTest {

    @Test
    void markAsReturned_setsStatusToReturned() {
        Loan loan = new Loan();
        loan.setStatus(LoanStatus.ACTIVE);

        loan.markAsReturned();

        assertEquals(LoanStatus.RETURNED, loan.getStatus());
    }

    @Test
    void markAsOverdue_setsStatusToOverdue() {
        Loan loan = new Loan();
        loan.setStatus(LoanStatus.ACTIVE);

        loan.markAsOverdue();

        assertEquals(LoanStatus.OVERDUE, loan.getStatus());
    }

    @Test
    void markAsActive_setsStatusToActive() {
        Loan loan = new Loan();
        loan.setStatus(LoanStatus.OVERDUE);

        loan.markAsActive();

        assertEquals(LoanStatus.ACTIVE, loan.getStatus());
    }
}