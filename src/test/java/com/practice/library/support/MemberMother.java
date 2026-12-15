package com.practice.library.support;

import java.time.LocalDate;
import java.util.List;

import com.practice.library.member.domain.Member;
import com.practice.library.member.domain.MemberStatus;
import com.practice.library.member.dto.CreateMemberRequest;
import com.practice.library.member.dto.MemberResponse;

public final class MemberMother {

	public static Member anActiveMember() {
		return new Member(1L, "Martin", "martin123@sanlorenzo.com", LocalDate.of(2026, 7, 1), MemberStatus.ACTIVE);
	}
	
	public static Member aSuspendedMember() {
		return new Member(14L, "Juan Cuervo", "cuervo123@sanlorenzo.com", LocalDate.of(2025, 1, 31), MemberStatus.SUSPENDED);
	}
	
	public static CreateMemberRequest aCreateMemberRequest() {
		return new CreateMemberRequest("Martin", "martin123@sanlorenzo.com", LocalDate.of(2026, 7, 1));
	}
	
	public static MemberResponse anActiveMemberResponse() {
		return new MemberResponse(1L, "Martin", "martin123@sanlorenzo.com", LocalDate.of(2026, 7, 1), MemberStatus.ACTIVE);
	}
	
	public static MemberResponse aSuspendedMemberResponse() {
		return new MemberResponse(14L, "Juan Cuervo", "cuervo123@sanlorenzo.com", LocalDate.of(2025, 1, 31), MemberStatus.SUSPENDED);
	}
	
	public static List<Member> aMemberList() {
		return List.of(anActiveMember(),
				new Member(2L, "Andate Fernando", "andate@fernando.com.ar", LocalDate.of(2024, 5, 31), MemberStatus.ACTIVE));
	}
	
	public static List<MemberResponse> aMemberResponseList() {
		return List.of(anActiveMemberResponse(),
				new MemberResponse(2L, "Andate Fernando", "andate@fernando.com.ar", LocalDate.of(2024, 5, 31), MemberStatus.ACTIVE));
	}
}
