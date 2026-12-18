package com.practice.library.loan.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.practice.library.book.domain.Book;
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
import com.practice.library.support.BookMother;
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
		public void returnsLoan(CreateLoanRequest request, Consumer<Loan> loanDatesInitializer, LoanStatus status) {
			
			Book loanedBook = BookMother.aBook();
			Loan toCreate = LoanMother.aLoanWithoutStatusAndDates();
			loanDatesInitializer.accept(toCreate);
			Loan created = new Loan(toCreate.getId(), request.loanDate(), request.expectedReturnDate(),
					request.actualReturnDate(), status, toCreate.getMember(), toCreate.getBook());
			
			when(bookService.get(request.bookId())).thenReturn(toCreate.getBook());
			when(memberService.get(request.memberId())).thenReturn(toCreate.getMember());
			when(loanMapper.toEntity(request)).thenReturn(toCreate);
			when(bookService.loanCopy(toCreate.getBook())).thenReturn(loanedBook);
			when(loanRepository.save(toCreate)).thenReturn(created);
			
			Loan result = loanService.create(request);
			assertSame(created, result);
			assertSame(loanedBook, toCreate.getBook());
			assertEquals(status, toCreate.getStatus());
			verify(loanRepository).save(toCreate);
		}
		
		static Stream<Arguments> validLoansProvider() {
		    return Stream.of(
		        Arguments.of(new CreateLoanRequest(3L, 7L, LocalDate.now().minusDays(30L), LocalDate.now().minusDays(14L), null),
		        		(Consumer<Loan>) loan -> {
		        			loan.setLoanDate(LocalDate.now().minusDays(30L));
		        			loan.setExpectedReturnDate(LocalDate.now().minusDays(14L));
		        		},
		        		Named.of(LoanStatus.OVERDUE.name(), LoanStatus.OVERDUE)),
		        Arguments.of(new CreateLoanRequest(3L, 7L, LocalDate.now(), LocalDate.now().plusDays(14L), null),
		        		(Consumer<Loan>) loan -> {
		        			loan.setLoanDate(LocalDate.now());
		        			loan.setExpectedReturnDate(LocalDate.now().plusDays(14L));
		        		},
		        		Named.of(LoanStatus.ACTIVE.name(), LoanStatus.ACTIVE))
		        );
		}
		
		@Test
		@DisplayName("Creates RETURNED loan.")
		public void returnsLoan() {
			
			CreateLoanRequest request = new CreateLoanRequest(3L, 7L, LocalDate.of(2026, 11, 30),
					LocalDate.of(2026, 12, 5), LocalDate.of(2026, 12, 4));
			Loan toCreate = LoanMother.aLoanWithoutStatusAndDates();
			toCreate.setLoanDate(LocalDate.of(2026, 11, 30));
			toCreate.setExpectedReturnDate(LocalDate.of(2026, 12, 5));
			toCreate.setActualReturnDate(LocalDate.of(2026, 12, 4));
			Loan created = new Loan(toCreate.getId(), request.loanDate(), request.expectedReturnDate(),
					request.actualReturnDate(), LoanStatus.RETURNED, toCreate.getMember(), toCreate.getBook());
			
			when(bookService.get(request.bookId())).thenReturn(toCreate.getBook());
			when(memberService.get(request.memberId())).thenReturn(toCreate.getMember());
			when(loanMapper.toEntity(request)).thenReturn(toCreate);
			when(loanRepository.save(toCreate)).thenReturn(created);
			
			Loan result = loanService.create(request);
			assertSame(created, result);
			assertEquals(LoanStatus.RETURNED, toCreate.getStatus());
			verify(bookService, never()).loanCopy(any());
		}
		
		@Test
		public void withSuspendedMemberAndActualReturnDate_savesAndReturnsReturnedLoan() {
			
			CreateLoanRequest request = new CreateLoanRequest(1L, 14L, LocalDate.of(2026, 10, 1), 
					LocalDate.of(2026, 10, 20), LocalDate.of(2026, 10, 17));
			Loan toCreate = new Loan(1L, MemberMother.aSuspendedMember(), BookMother.aBook());
			toCreate.setLoanDate(LocalDate.of(2026, 10, 1));
			toCreate.setExpectedReturnDate(LocalDate.of(2026, 10, 20));
			toCreate.setActualReturnDate(LocalDate.of(2026, 10, 17));
			Loan created = new Loan(1L, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 20), LocalDate.of(2026, 10, 17),
					LoanStatus.RETURNED, MemberMother.aSuspendedMember(), BookMother.aBook());
			
			when(bookService.get(request.bookId())).thenReturn(toCreate.getBook());
			when(memberService.get(request.memberId())).thenReturn(toCreate.getMember());
			when(loanMapper.toEntity(request)).thenReturn(toCreate);
			when(loanRepository.save(toCreate)).thenReturn(created);
			
			Loan result = loanService.create(request);
			assertSame(created, result);
			assertEquals(LoanStatus.RETURNED, toCreate.getStatus());
			verify(bookService, never()).loanCopy(any());
			verify(loanRepository).save(toCreate);
			verifyNoMoreInteractions(loanRepository);
		}
		
		@Test
		public void withExpectedReturnDateEqualToLoanDate_isAccepted() {

			LocalDate loanDate = LocalDate.of(2026, 11, 15);
			Book book = BookMother.aBook();
			Book loanedBook = BookMother.aBook();
			Member member = MemberMother.anActiveMember();
			Loan loan = new Loan(5L, loanDate, loanDate, null, member, book);
			Loan saved = LoanMother.anOverdueLoan();
			CreateLoanRequest request = new CreateLoanRequest(book.getId(), member.getId(), loanDate, loanDate, null);

			when(bookService.get(request.bookId())).thenReturn(book);
			when(memberService.get(request.memberId())).thenReturn(member);
			when(loanMapper.toEntity(request)).thenReturn(loan);
			when(bookService.loanCopy(book)).thenReturn(loanedBook);
			when(loanRepository.save(loan)).thenReturn(saved);

			Loan result = loanService.create(request);

			assertSame(saved, result);
			assertEquals(LoanStatus.OVERDUE, loan.getStatus());
			assertSame(loanedBook, loan.getBook());
			verify(bookService).loanCopy(book);
		}

		@Test
		public void withActualReturnDateEqualToLoanDate_isAcceptedAsReturned() {

			LocalDate loanDate = LocalDate.of(2026, 11, 15);
			LocalDate expectedReturnDate = LocalDate.of(2026, 11, 20);
			Book book = BookMother.aBook();
			Member member = MemberMother.anActiveMember();
			Loan loan = new Loan(5L, loanDate, expectedReturnDate, loanDate, null, member, book);
			Loan saved = LoanMother.aReturnedLoan();
			CreateLoanRequest request = new CreateLoanRequest(book.getId(), member.getId(), loanDate,
					expectedReturnDate, loanDate);

			when(bookService.get(request.bookId())).thenReturn(book);
			when(memberService.get(request.memberId())).thenReturn(member);
			when(loanMapper.toEntity(request)).thenReturn(loan);
			when(loanRepository.save(loan)).thenReturn(saved);

			Loan result = loanService.create(request);

			assertSame(saved, result);
			assertEquals(LoanStatus.RETURNED, loan.getStatus());
			verify(bookService, never()).loanCopy(any());
		}
		
		@ParameterizedTest(name = "With {0} return date before loan date throws BusinessRuleException.")
		@MethodSource("loansWithInvalidDatesProvider")
		public void withInvalidDate_throwsBusinessRuleException(String arg, Consumer<Loan> invalidator) {
			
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
	        assertEquals(List.of(arg), exception.getArgs());
	        verify(loanRepository, never()).save(any());
		}
		
		static Stream<Arguments> loansWithInvalidDatesProvider() {
			return Stream.of(
		            Arguments.of(
		                Named.of("expected", "esperada"),
		                (Consumer<Loan>) loan -> loan.setExpectedReturnDate(loan.getLoanDate().minusDays(1L))),
		            Arguments.of(
		                Named.of("actual", "actual"),
		                (Consumer<Loan>) loan -> loan.setActualReturnDate(loan.getLoanDate().minusDays(1L)))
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
		    assertEquals(LocalDate.now(), returned.getActualReturnDate());
		    verify(bookService).returnCopy(toReturn.getBook().getId());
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
			verifyNoInteractions(bookService);
		}
		
		@Test
		public void returned_throwsBusinessRuleException() {
			
			Loan returned = LoanMother.aReturnedLoan();
			
			when(loanRepository.findById(3L)).thenReturn(Optional.of(returned));
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> loanService.markAsReturned(3L));
			
			assertEquals("loan.already.returned", exception.getCode());
			verifyNoMoreInteractions(loanRepository);
			verifyNoInteractions(bookService);
		}
	}
	
	@Nested
	class Get {
		
		@Test()
		public void returnsLoan() {
			
			Loan loan = LoanMother.anActiveLoan();
			
			when(loanRepository.findById(1L)).thenReturn(Optional.of(loan));
			
			Loan result = loanService.get(1L);
			assertSame(loan, result);
			verifyNoMoreInteractions(loanRepository);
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

	@Nested
	class CheckOverdue {
		
		@Test
		public void getsExpiredLoans_changesStatus_andReturnsListOfLoan() {
			
			List<Loan> toMarkAsOverdue = LoanMother.toMarkAsOverdueLoanList();
			
			when(loanRepository.findByStatusAndExpectedReturnDateBefore(LoanStatus.ACTIVE, LocalDate.now()))
				.thenReturn(toMarkAsOverdue);
			
			loanService.checkOverdue();
			
			assertAll(toMarkAsOverdue.stream()
				    .map(loan -> (Executable) () -> assertEquals(LoanStatus.OVERDUE, loan.getStatus())));
//			assertTrue(toMarkAsOverdue.stream().allMatch(loan -> loan.getStatus() == LoanStatus.OVERDUE));
			verify(loanRepository).saveAll(toMarkAsOverdue);
		}
	}
}
