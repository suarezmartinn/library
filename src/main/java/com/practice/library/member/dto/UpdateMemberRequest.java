package com.practice.library.member.dto;

import com.practice.library.member.domain.MemberStatus;

import jakarta.validation.constraints.NotBlank;

public record UpdateMemberRequest(
	@NotBlank String name,
	@NotBlank String email,
	@NotBlank MemberStatus status
) {}