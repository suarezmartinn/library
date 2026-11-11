package com.practice.library.member.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;

public record CreateMemberRequest(
		@NotBlank(message = "{member.missing.name}")
		String name,
		@NotBlank(message = "{member.missing.email}")
		@Email(message = "{member.wrong.email}")
		String email,
		@PastOrPresent(message = "{member.wrong.date}")
		LocalDate registrationDate
) {}