package com.practice.library.member.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UpdateMemberRequest(
	@NotBlank(message = "El nombre no puede estar vacío")
	String name,
	@NotBlank(message = "El email es obligatorio")
	@Email(message = "El formato del email debe ser nombre@dominio")
	String email
) {}