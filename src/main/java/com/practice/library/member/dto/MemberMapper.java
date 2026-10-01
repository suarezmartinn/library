package com.practice.library.member.dto;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.practice.library.member.domain.Member;
import com.practice.library.member.domain.MemberStatus;

@Component
public class MemberMapper {

	public Member toEntity(CreateMemberRequest request) {
		Member member = new Member();
		member.setName(request.name());
		member.setEmail(request.email());
		member.setStatus(MemberStatus.ACTIVE);
		//Objects.requireNonNullElse(request.registrationDate(), LocalDate.now());
		member.setRegistrationDate(request.registrationDate() != null ? request.registrationDate() :  LocalDate.now());
		return member;
	}
	
	public MemberResponse toResponse(Member member) {
		return new MemberResponse(member.getId(), member.getName(),
				member.getEmail(), member.getRegistrationDate(), member.getStatus());
	}
	
	public void updateMember(Member member, UpdateMemberRequest request) {
		member.setName(request.name());
		member.setEmail(request.email());
		member.setStatus(request.status());
	}
}
