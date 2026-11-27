package com.practice.library.loan.controller;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.practice.library.loan.domain.Loan;
import com.practice.library.loan.dto.CreateLoanRequest;
import com.practice.library.loan.dto.LoanMapper;
import com.practice.library.loan.dto.LoanResponse;
import com.practice.library.loan.service.LoanService;
import com.practice.library.support.LoanMother;

import tools.jackson.databind.ObjectMapper;

/*
 * Supuestos sobre LoanController (ajustar si difieren):
 *   POST /loans                  -> 201, recibe CreateLoanRequest
 *   POST /loans/{id}/return      -> 200
 *   GET  /loans/overdue          -> 200, lista
 *   GET  /loans?memberId={id}    -> 200, lista (memberId obligatorio)
 * Las reglas de negocio (socio suspendido, fechas, stock) se prueban en LoanServiceTest,
 * y el mapeo de excepciones en GlobalExceptionHandlerTest.
 */
@WebMvcTest(LoanController.class)
public class LoanControllerTest {

	@Autowired
	MockMvc mockMvc;
	@Autowired
	ObjectMapper objectMapper;
	@MockitoBean
	LoanService loanService;
	@MockitoBean
	LoanMapper loanMapper;

	@Test
	public void createLoan_returns201_withCreatedLoan() throws Exception {

		CreateLoanRequest request = LoanMother.aCreateLoanRequest();
		Loan loan = LoanMother.aLoan();
		LoanResponse response = LoanMother.anActiveLoanResponse();

		when(loanService.create(request)).thenReturn(loan);
		when(loanMapper.toResponse(loan)).thenReturn(response);

		mockMvc.perform(post("/loans")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsBytes(request)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.keys()", containsInAnyOrder(
					"id", "loanDate", "expectedReturnDate", "status", "memberId", "bookId")))
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.loanDate").value("2026-11-20"))
			.andExpect(jsonPath("$.expectedReturnDate").value("2026-12-04"))
			.andExpect(jsonPath("$.status").value("ACTIVE"))
			.andExpect(jsonPath("$.memberId").value(7))
			.andExpect(jsonPath("$.bookId").value(3));
	}

	@Test
	public void createLoan_withoutOptionalDates_returns201() throws Exception {

		CreateLoanRequest request = new CreateLoanRequest(3L, 7L, null, LocalDate.of(2026, 12, 4), null);
		Loan loan = LoanMother.aLoan();

		when(loanService.create(request)).thenReturn(loan);
		when(loanMapper.toResponse(loan)).thenReturn(LoanMother.anActiveLoanResponse());

		mockMvc.perform(post("/loans")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsBytes(request)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(1));
	}

	@Test
	public void markLoanAsReturned_returns200_withReturnedLoan() throws Exception {

		Loan returned = LoanMother.aLoan();

		when(loanService.markAsReturned(1L)).thenReturn(returned);
		when(loanMapper.toResponse(returned)).thenReturn(LoanMother.aReturnedLoanResponse());

		mockMvc.perform(post("/loans/1/return").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.status").value("RETURNED"));
	}

	@Test
	public void getOverdueLoans_returns200_withOverdueLoans() throws Exception {

		List<Loan> loans = LoanMother.aLoanList();
		List<LoanResponse> responses = LoanMother.anOverdueLoanResponseList();

		when(loanService.getOverdueLoans()).thenReturn(loans);
		when(loanMapper.toListResponse(loans)).thenReturn(responses);

		mockMvc.perform(get("/loans/overdue").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(2)))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].status").value("OVERDUE"))
			.andExpect(jsonPath("$[1].id").value(2))
			.andExpect(jsonPath("$[1].status").value("OVERDUE"));
	}

	@Test
	public void getOverdueLoans_withNoOverdueLoans_returns200_withEmptyList() throws Exception {

		when(loanService.getOverdueLoans()).thenReturn(Collections.emptyList());
		when(loanMapper.toListResponse(Collections.emptyList())).thenReturn(Collections.emptyList());

		mockMvc.perform(get("/loans/overdue").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	public void getLoansByMember_returns200_withMemberLoans() throws Exception {

		List<Loan> loans = LoanMother.aLoanList();
		List<LoanResponse> responses = LoanMother.aMemberLoanResponseList();

		when(loanService.getLoansByMember(7L)).thenReturn(loans);
		when(loanMapper.toListResponse(loans)).thenReturn(responses);

		mockMvc.perform(get("/loans")
				.param("memberId", "7")
				.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(2)))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].status").value("ACTIVE"))
			.andExpect(jsonPath("$[1].id").value(2))
			.andExpect(jsonPath("$[1].status").value("RETURNED"));
	}

	@Test
	public void getLoansByMember_withNoLoans_returns200_withEmptyList() throws Exception {

		when(loanService.getLoansByMember(7L)).thenReturn(Collections.emptyList());
		when(loanMapper.toListResponse(Collections.emptyList())).thenReturn(Collections.emptyList());

		mockMvc.perform(get("/loans")
				.param("memberId", "7")
				.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	public void createLoan_withoutBookMemberAndExpectedReturnDate_returns400() throws Exception {

		mockMvc.perform(post("/loans")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[*].field",
					containsInAnyOrder("bookId", "memberId", "expectedReturnDate")));

		verifyNoInteractions(loanService);
	}

	@Test
	public void createLoan_withFutureLoanAndReturnDates_returns400() throws Exception {

		LocalDate tomorrow = LocalDate.now().plusDays(1);
		CreateLoanRequest request = new CreateLoanRequest(3L, 7L, tomorrow, tomorrow.plusDays(14), tomorrow);

		mockMvc.perform(post("/loans")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsBytes(request)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("loanDate", "actualReturnDate")));

		verifyNoInteractions(loanService);
	}

	@Test
	public void getLoansByMember_withoutMemberId_returns400() throws Exception {

		mockMvc.perform(get("/loans").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isBadRequest());

		verifyNoInteractions(loanService);
	}
}