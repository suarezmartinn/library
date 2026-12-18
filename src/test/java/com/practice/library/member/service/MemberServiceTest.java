package com.practice.library.member.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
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

import com.practice.library.common.exception.BusinessRuleException;
import com.practice.library.common.exception.ResourceNotFoundException;
import com.practice.library.loan.domain.LoanStatus;
import com.practice.library.loan.repository.LoanRepository;
import com.practice.library.member.domain.Member;
import com.practice.library.member.domain.MemberStatus;
import com.practice.library.member.dto.MemberMapper;
import com.practice.library.member.dto.UpdateMemberRequest;
import com.practice.library.member.repository.MemberRepository;
import com.practice.library.support.MemberMother;

@ExtendWith(MockitoExtension.class)
public class MemberServiceTest {

	@Mock
	MemberRepository memberRepository;
	@Mock
	MemberMapper memberMapper;
	@Mock
	LoanRepository loanRepository;
	
	@InjectMocks
	MemberService memberService;
	
	@Nested
	class Create {
		
		@Test
		public void savesAndReturnsMember() {
			
			Member toSave = MemberMother.anActiveMember();
			Member saved = MemberMother.anActiveMember();
			
			when(memberRepository.existsByEmail(toSave.getEmail())).thenReturn(false);
			when(memberRepository.save(toSave)).thenReturn(saved);
			
			Member created = memberService.create(toSave);
			assertSame(saved, created);
			verify(memberRepository).existsByEmail("martin123@sanlorenzo.com");
			verify(memberRepository).save(toSave);
			verifyNoMoreInteractions(memberRepository);
		}
		
		@Test
		public void withExistingEmail_throwsBusinessRuleException() {
			
			Member member = MemberMother.anActiveMember();
			
			when(memberRepository.existsByEmail(member.getEmail())).thenReturn(true);
			BusinessRuleException exception = assertThrows(BusinessRuleException.class, () -> memberService.create(member));
			
			assertEquals("member.already.exists", exception.getCode());
			assertEquals(List.of(member.getEmail()), exception.getArgs());
			verify(memberRepository, never()).save(any());
		}
	}
	
	@Nested
	class Update {
		
		@Test
		public void savesAndReturnsMember() {
			
			Member toUpdate = MemberMother.anActiveMember();
			UpdateMemberRequest request = new UpdateMemberRequest("Martin Suarez", "martin123@sanlorenzo.com");
			Member updated = new Member(1L, "Martin Suarez", "martin123@sanlorenzo.com",
					LocalDate.of(2026, 7, 1), MemberStatus.ACTIVE);
			
			when(memberRepository.findById(1L)).thenReturn(Optional.of(toUpdate));
			when(memberRepository.save(toUpdate)).thenReturn(updated);
			
			Member result = memberService.update(1L, request);
			assertSame(updated, result);
			verify(memberRepository, never()).existsByEmail(any());
			verify(memberMapper).updateMember(toUpdate, request);
			verify(memberRepository).save(toUpdate);
			verifyNoMoreInteractions(memberRepository);
		}
		
		@Test
		@DisplayName("Normalize email before updating.")
		public void withUpperCaseEmailPaddedWithSpaces_normalizesSavesAndReturnsMember() {
			
			Member toUpdate = MemberMother.anActiveMember();
			UpdateMemberRequest request = new UpdateMemberRequest("Martin", "  MARTIN1234@SANlorenzo.COM ");
			Member updated = new Member(1L, "Martin", "martin1234@sanlorenzo.com",
					LocalDate.of(2026, 7, 1), MemberStatus.ACTIVE);
			
			when(memberRepository.findById(1L)).thenReturn(Optional.of(toUpdate));
			when(memberRepository.existsByEmail("martin1234@sanlorenzo.com")).thenReturn(false);
			when(memberRepository.save(toUpdate)).thenReturn(updated);
			
			Member result = memberService.update(1L, request);
			assertEquals(updated, result);
			verify(memberMapper).updateMember(toUpdate, request);
			verify(memberRepository).save(toUpdate);
			verifyNoMoreInteractions(memberRepository);
		}
		
		@Test
		public void withExistingEmail_throwsBusinessRuleException() {
			
			Member toUpdate = new Member(4L, "Raul Portal", "raul@portal.com", LocalDate.of(2026, 12, 1), MemberStatus.ACTIVE);
			UpdateMemberRequest request = new UpdateMemberRequest("Raul Portal", "martin123@sanlorenzo.com");
			
			when(memberRepository.findById(4L)).thenReturn(Optional.of(toUpdate));
			when(memberRepository.existsByEmail(request.email())).thenReturn(true);
			BusinessRuleException exception = assertThrows(BusinessRuleException.class, 
					() -> memberService.update(4L, request));
			
			assertEquals("member.already.exists", exception.getCode());
			verify(memberMapper, never()).updateMember(any(), any());
			verifyNoMoreInteractions(memberRepository);
		}
		
		@Test
		public void suspended_throwsBusinessRuleException() {
			
			Member toUpdate = MemberMother.aSuspendedMember();
			UpdateMemberRequest request = new UpdateMemberRequest("Juan Martin Cuervo", "cuervo123@sanlorenzo.com");
			
			when(memberRepository.findById(14L)).thenReturn(Optional.of(toUpdate));
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> memberService.update(14L, request));
			
			assertEquals("member.not.active", exception.getCode());
			verify(memberRepository).findById(14L);
			verify(memberMapper, never()).updateMember(any(), any());
			verifyNoMoreInteractions(memberRepository);
		}
	}
	
	@Nested
	class Get {
		
		@ParameterizedTest(name = "Returns {0} member")
		@MethodSource("membersProvider")
		public void returnsMember(Member member) {
			
			when(memberRepository.findById(1L)).thenReturn(Optional.of(member));
			
			Member result = memberService.get(1L);
			assertSame(member, result);
			verify(memberRepository).findById(1L);
		}
		
		static Stream<Arguments> membersProvider() {
			return Stream.of(
						Arguments.of(Named.of("ACTIVE", MemberMother.anActiveMember())),
						Arguments.of(Named.of("SUSPENDED", MemberMother.aSuspendedMember()))
					);
		}
		
		@Test
		public void nonExistent_throwsResourceNotFoundException() {
			
			when(memberRepository.findById(21L)).thenReturn(Optional.empty());
			
			ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
					() -> memberService.get(21L));
			
			assertEquals("member.not.exists", exception.getCode());
			verify(memberRepository).findById(21L);
			verifyNoMoreInteractions(memberRepository);
		}
	}
	
	@Nested
	class GetAll {
		
		@Test
		public void returnsListOfMember() {
			
			List<Member> members = MemberMother.aMemberList();
			
			when(memberRepository.findAll()).thenReturn(members);
			
			List<Member> result = memberService.getAll();
			assertSame(members, result);
			verify(memberRepository).findAll();
		}
	}
	
	@Nested
	class StatusManagement {
		
		@Test
		public void activatesAndReturnsMember() {
			
			Member toActivate = MemberMother.aSuspendedMember();
			Member activated = MemberMother.aSuspendedMember();
			activated.activate();
			
			when(memberRepository.findById(14L)).thenReturn(Optional.of(toActivate));
			when(memberRepository.save(toActivate)).thenReturn(activated);
			
			Member result = memberService.activate(14L);
			assertEquals(true, toActivate.isActive());
			assertSame(activated, result);
			verify(memberRepository).findById(14L);
			verify(memberRepository).save(toActivate);
		}
		
		@Test
		@DisplayName("Trying to activate a Member already active throws BusinessRuleException.")
		public void alreadyActive_throwsBusinessRuleException() {
			
			Member alreadyActive = MemberMother.anActiveMember();
			
			when(memberRepository.findById(1L)).thenReturn(Optional.of(alreadyActive));
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> memberService.activate(1L));
			
			assertEquals("member.already.active", exception.getCode());
			verify(memberRepository).findById(1L);
			verifyNoMoreInteractions(memberRepository);
		}		

		@Test
		public void suspendsAndReturnsMember() {
			
			Member toSuspend = MemberMother.anActiveMember();
			Member suspended = MemberMother.anActiveMember();
			suspended.suspend();
			
			when(memberRepository.findById(1L)).thenReturn(Optional.of(toSuspend));
			when(memberRepository.save(toSuspend)).thenReturn(suspended);
			
			Member result = memberService.suspend(1L);
			assertEquals(false, toSuspend.isActive());
			assertSame(suspended, result);
			verify(memberRepository).findById(1L);
			verify(memberRepository).save(toSuspend);
		}
		
		@Test
		@DisplayName("Trying to suspend a Member already suspeded throws BusinessRuleException.")
		public void alreadySuspended_throwsBusinessRuleException() {
			
			Member toSuspend = MemberMother.aSuspendedMember();
			
			when(memberRepository.findById(14L)).thenReturn(Optional.of(toSuspend));
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> memberService.suspend(14L));
			
			assertEquals("member.already.suspended", exception.getCode());
			verify(memberRepository).findById(14L);
			verify(loanRepository, never()).existsByMemberAndStatusIn(any(), any());
			verifyNoMoreInteractions(memberRepository);
		}
		
		@Test
		@DisplayName("Trying to suspend a Member with active loans throws BusinessRuleException.")
		public void withActiveLoans_throwsBusinessRuleException() {
			
			Member toSuspend = MemberMother.anActiveMember();
			
			when(memberRepository.findById(1L)).thenReturn(Optional.of(toSuspend));
			when(loanRepository.existsByMemberAndStatusIn(toSuspend, LoanStatus.UNRETURNED)).thenReturn(true);
			BusinessRuleException exception = assertThrows(BusinessRuleException.class,
					() -> memberService.suspend(1L));
			
			assertEquals("member.cant.delete", exception.getCode());
			verify(memberRepository).findById(1L);
			verify(loanRepository).existsByMemberAndStatusIn(toSuspend, EnumSet.of(LoanStatus.ACTIVE, LoanStatus.OVERDUE));
			verifyNoMoreInteractions(memberRepository);
		}
		
		@DisplayName("Trying to change a non-existent member's status throws ResourceNotFoundException.")
		@ParameterizedTest(name = "Should throw ResourceNotFoundException when executing {0} on non-existent member")
	    @MethodSource("statusActions")
	    void nonExistent_throwsResourceNotFound(String actionName, BiConsumer<MemberService, Long> statusAction) {
	        
			long nonExistentId = 3L;
	        when(memberRepository.findById(nonExistentId)).thenReturn(Optional.empty());

	        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
	                () -> statusAction.accept(memberService, nonExistentId));

	        assertEquals("member.not.exists", exception.getCode());
	        verify(memberRepository).findById(nonExistentId);
	        verifyNoMoreInteractions(memberRepository);
	    }

	    private static Stream<Arguments> statusActions() {
	    	return Stream.of(
	                Arguments.of("activate", (BiConsumer<MemberService, Long>) MemberService::activate),
	                Arguments.of("suspend", (BiConsumer<MemberService, Long>) MemberService::suspend)
	        );
	    }
	}
}
