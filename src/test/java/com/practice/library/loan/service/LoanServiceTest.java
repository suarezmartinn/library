package com.practice.library.loan.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.practice.library.book.service.BookService;
import com.practice.library.common.exception.BusinessRuleException;
import com.practice.library.common.exception.ResourceNotFoundException;
import com.practice.library.loan.domain.Loan;
import com.practice.library.loan.domain.LoanStatus;
import com.practice.library.loan.dto.CreateLoanRequest;
import com.practice.library.loan.dto.LoanMapper;
import com.practice.library.loan.repository.LoanRepository;
import com.practice.library.member.domain.Member;
import com.practice.library.member.service.MemberService;
import com.practice.library.support.LoanMother;
import com.practice.library.support.MemberMother;

@ExtendWith(MockitoExtension.class)
public class LoanServiceTest {

	@Mock
	LoanRepository loanRepository;
	@Mock
	LoanMapper loanMapper;
	@Mock
	BookService bookService;
	@Mock
	MemberService memberService;
	
	@InjectMocks
	LoanService loanService;
	
	@Nested
	class Create {
		
		@ParameterizedTest(name = "Creates {2} loan.")
		@MethodSource("validLoansProvider")
		public void returnsLoan(CreateLoanRequest request, Loan loan, LoanStatus status) {
			
			when(bookService.get(request.bookId())).thenReturn(loan.getBook());
			when(memberService.get(request.memberId())).thenReturn(loan.getMember());
			when(loanMapper.toEntity(request)).thenReturn(loan);
			when(loanRepository.save(loan)).thenReturn(loan);
			
			Loan result = loanService.create(request);
			assertSame(loan, result);
			assertEquals(status, result.getStatus());
			verify(loanRepository).save(loan);
		}
		
		static Stream<Arguments> validLoansProvider() {
		    return Stream.of(
		        Arguments.of(new CreateLoanRequest(3L, 7L, LocalDate.of(2026, 11, 15), LocalDate.of(2026, 12, 1), null),
		        		LoanMother.anOverdueLoan(),
		        		Named.of(LoanStatus.OVERDUE.name(), LoanStatus.OVERDUE)),
		        Arguments.of(LoanMother.aCreateLoanRequest(),
		        		LoanMother.anActiveLoan(),
		        		Named.of(LoanStatus.ACTIVE.name(), LoanStatus.ACTIVE)),
		        Arguments.of(new CreateLoanRequest(3L, 7L, LocalDate.of(2026, 11, 30), 
						LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 4)),
		        		LoanMother.aReturnedLoan(),
		        		Named.of(LoanStatus.RETURNED.name(), LoanStatus.RETURNED)));
		}
		
		@ParameterizedTest(name = "With {0} return date before loan date throws BusinessRuleException.")
		@MethodSource("loansWithInvalidDatesProvider")
		public void withInvalidDate_throwsBusinessRuleException(Consumer<Loan> invalidator) {
			
			Loan loan = LoanMother.anActiveLoan();
			invalidator.accept(loan);			
			CreateLoanRequest request = new CreateLoanRequest(
					loan.getBook().getId(),
					loan.getMember().getId(),
					loan.getLoanDate(),
					loan.getExpectedReturnDate(),
					loan.getActualReturnDate()
			);
			
			when(bookService.get(request.bookId())).thenReturn(loan.getBook());
			when(memberService.get(request.memberId())).thenReturn(loan.getMember());
			when(loanMapper.toEntity(request)).thenReturn(loan);
			
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
		            () -> loanService.create(request));

	        assertEquals("loan.invalid.date", exception.getCode());
	        verify(loanRepository, never()).save(any());
		}
		
		static Stream<Arguments> loansWithInvalidDatesProvider() {
			return Stream.of(
		            Arguments.of(
		                Named.of("expected",
		                    (Consumer<Loan>) loan -> loan.setExpectedReturnDate(loan.getLoanDate().minusDays(1L)))),
		            Arguments.of(
		                Named.of("actual",
		                    (Consumer<Loan>) loan -> loan.setActualReturnDate(loan.getLoanDate().minusDays(1L))))
		            );
		}
		
		@Test
		public void withInactiveMember_throwsBusinessRuleException() {
			
			CreateLoanRequest request = LoanMother.aCreateLoanRequest();
			Loan loan = LoanMother.anActiveLoan();
			loan.setMember(MemberMother.aSuspendedMember());
			
			when(bookService.get(request.bookId())).thenReturn(loan.getBook());
			when(memberService.get(request.memberId())).thenReturn(loan.getMember());
			when(loanMapper.toEntity(request)).thenReturn(loan);
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> loanService.create(request));
			
			assertEquals("member.not.active", exception.getCode());
			verify(bookService, never()).loanCopy(any());
			verifyNoInteractions(loanRepository);
		}
	}
	
	@Nested
	class Return {
		
		@ParameterizedTest(name = "Returning {0} Loan.")
		@MethodSource("unreturnedLoansProvider")
		void unreturned_marksAsReturned(Loan toReturn) {
			
		    when(loanRepository.findById(toReturn.getId())).thenReturn(Optional.of(toReturn));
		    when(loanRepository.save(toReturn)).thenReturn(toReturn);

		    Loan returned = loanService.markAsReturned(toReturn.getId());

		    assertSame(toReturn, returned);
		    assertEquals(LoanStatus.RETURNED, toReturn.getStatus());
		    verify(loanRepository).save(toReturn);
		    verifyNoMoreInteractions(loanRepository);
		}

		static Stream<Arguments> unreturnedLoansProvider() {
		    return Stream.of(
		        Arguments.of(Named.of(LoanStatus.ACTIVE.name(), LoanMother.anActiveLoan())),
		        Arguments.of(Named.of(LoanStatus.OVERDUE.name(), LoanMother.anOverdueLoan())));
		}
		
		@Test
		public void nonExistent_throwsResourceNotFoundException() {
			
			when(loanRepository.findById(1L)).thenReturn(Optional.empty());
			ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
					() -> loanService.markAsReturned(1L));
			
			assertEquals("loan.not.exists", exception.getCode());
			verify(loanRepository).findById(1L);
			verifyNoMoreInteractions(loanRepository);
		}
		
		@Test
		public void returned_throwsBusinessRuleException() {
			
			Loan returned = LoanMother.aReturnedLoan();
			
			when(loanRepository.findById(3L)).thenReturn(Optional.of(returned));
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> loanService.markAsReturned(3L));
			
			assertEquals("loan.already.returned", exception.getCode());
			verifyNoMoreInteractions(loanRepository);
		}
	}
	
	@Nested
	class Get {
		
		@ParameterizedTest(name="Returns {1} Loan")
		@MethodSource("loansProvider")
		public void returnsLoan(long id, LoanStatus status, Loan loan) {
			
			when(loanRepository.findById(id)).thenReturn(Optional.of(loan));
			
			Loan result = loanService.get(id);
			assertEquals(status, result.getStatus());
			verifyNoMoreInteractions(loanRepository);
		}
		
		static Stream<Arguments> loansProvider() {
		    return Stream.of(
		        Arguments.of(1L, Named.of(LoanStatus.OVERDUE.name(), LoanStatus.OVERDUE), LoanMother.anOverdueLoan()),
		        Arguments.of(2L, Named.of(LoanStatus.ACTIVE.name(), LoanStatus.ACTIVE), LoanMother.anActiveLoan()),
		        Arguments.of(3L, Named.of(LoanStatus.RETURNED.name(), LoanStatus.RETURNED), LoanMother.aReturnedLoan()));
		}
		
		@Test
		public void nonExistent_throwsResourceNotFound() {
			
			when(loanRepository.findById(4L)).thenReturn(Optional.empty());
			ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
					() -> loanService.get(4L));
			
			assertEquals("loan.not.exists", exception.getCode());
			verifyNoMoreInteractions(loanRepository);
		}
	}
	
	@Nested
	class GetAll {
		
		@Test
		public void returnsLoanList() {
			
			List<Loan> loans = LoanMother.aLoanList();
			
			when(loanRepository.findAll()).thenReturn(loans);
			List<Loan> result = loanService.getAll();
			
			assertSame(loans, result);
			verifyNoMoreInteractions(loanRepository);
		}
	}
	
	@Nested
	class GetByMember {
		
		@Test
		public void returnsLoanListWithSameMember() {
		    
			Member member = MemberMother.anActiveMember();
		    List<Loan> loansByMember = LoanMother.aMemberLoanList();

		    when(memberService.get(member.getId())).thenReturn(member);
		    when(loanRepository.findByMember(member)).thenReturn(loansByMember);

		    List<Loan> result = loanService.getByMember(member.getId());

		    assertSame(loansByMember, result);
		    verify(memberService).get(member.getId());
		    verify(loanRepository).findByMember(member);
		    verifyNoMoreInteractions(memberService, loanRepository);
		}
	}
	
	@Nested
	class GetOverdue {
		
		@Test
		public void returnsOverdueLoanList() {
			
			List<Loan> overdue = LoanMother.aLoanList();
			
			when(loanRepository.findByStatus(LoanStatus.OVERDUE)).thenReturn(overdue);
			
			List<Loan> results = loanService.getOverdue();
			assertSame(overdue, results);
			verify(loanRepository).findByStatus(LoanStatus.OVERDUE);
			verifyNoMoreInteractions(loanRepository);
		}
	}
	
//	TODO: el metodo es void y scheduled. Buscar como se testea.
//	@Nested
//	class checkOverdue {
//		
//		@Test
//		public void test() {
//			List<Loan> toMarkAsOverdue = LoanMother.toMarkAsOverdueLoanList();
//			
//			when(loanRepository.findByStatusAndExpectedReturnDateBefore(LoanStatus.ACTIVE, LocalDate.now()))
//				.thenReturn(toMarkAsOverdue);
//			
//			List<Loan> result = loanService.checkOverdue();
//		}
//	}
}
