package com.practice.library.member.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateMemberRequest(
	@NotBlank(message = "{member.missing.name}")
	String name,
	@NotBlank(message = "{member.missing.email}")
	@Email(message = "{member.wrong.email}")
	String email
) {}