package com.practice.library.loan.dto;

import com.practice.library.loan.domain.Loan;
import com.practice.library.support.LoanMother;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LoanMapperTest {

    private final LoanMapper mapper = new LoanMapper();

    @Test
    void toEntity_setsDatesCorrectly() {
        LocalDate loanDate = LocalDate.of(2026, 11, 20);
        LocalDate expectedReturnDate = LocalDate.of(2026, 12, 4);
        CreateLoanRequest request = new CreateLoanRequest(3L, 7L, loanDate, expectedReturnDate, null);

        Loan loan = mapper.toEntity(request);

        assertEquals(loanDate, loan.getLoanDate());
        assertEquals(expectedReturnDate, loan.getExpectedReturnDate());
        assertNull(loan.getActualReturnDate());
    }

    @Test
    void toEntity_usesCurrentDateWhenLoanDateIsNull() {
        CreateLoanRequest request = new CreateLoanRequest(3L, 7L, null, LocalDate.of(2026, 12, 4), null);

        Loan loan = mapper.toEntity(request);

        assertNotNull(loan.getLoanDate());
        assertEquals(LocalDate.now(), loan.getLoanDate());
    }

    @Test
    void toResponse_mapsAllFields() {
        Loan loan = LoanMother.anActiveLoan();

        LoanResponse response = mapper.toResponse(loan);

        assertEquals(loan.getId(), response.id());
        assertEquals(loan.getLoanDate(), response.loanDate());
        assertEquals(loan.getExpectedReturnDate(), response.expectedReturnDate());
        assertEquals(loan.getStatus(), response.status());
        assertEquals(loan.getMember().getId(), response.memberId());
        assertEquals(loan.getBook().getId(), response.bookId());
    }

    @Test
    void toListResponse_mapsEachLoan() {
        List<Loan> loans = LoanMother.aLoanList();

        List<LoanResponse> responses = mapper.toListResponse(loans);

        assertEquals(loans.size(), responses.size());
        assertEquals(loans.get(0).getId(), responses.get(0).id());
        assertEquals(loans.get(1).getId(), responses.get(1).id());
    }
}