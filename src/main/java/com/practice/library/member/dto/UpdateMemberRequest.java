package com.practice.library.member.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateMemberRequest(
	@NotBlank String name,
	@NotBlank String email
) {}