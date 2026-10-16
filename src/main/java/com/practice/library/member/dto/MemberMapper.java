package com.practice.library.member.dto;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Component;

import com.practice.library.member.domain.Member;
import com.practice.library.member.domain.MemberStatus;

@Component
public class MemberMapper {

	public Member toEntity(CreateMemberRequest request) {
		Member member = new Member();
		member.setName(request.name().trim());
		member.setEmail(request.email().trim().toLowerCase());
		member.setStatus(MemberStatus.ACTIVE);
		member.setRegistrationDate(request.registrationDate() != null ? request.registrationDate() :  LocalDate.now());
		return member;
	}
	
	public MemberResponse toResponse(Member member) {
		return new MemberResponse(member.getId(), member.getName(),
				member.getEmail(), member.getRegistrationDate(), member.getStatus());
	}
	
	public List<MemberResponse> toListResponse(List<Member> members) {
		
		return members.stream().map(this::toResponse).toList();
	}
	
	public void updateMember(Member member, UpdateMemberRequest request) {
		member.setName(request.name().trim());
		member.setEmail(request.email().trim().toLowerCase());
	}
}
