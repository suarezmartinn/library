package com.practice.library.member.dto;

import java.time.LocalDate;

import com.practice.library.member.domain.MemberStatus;

public record MemberResponse(
		Long id,
		String name,
		String email,
		LocalDate registrationDate,
		MemberStatus status
) {}
