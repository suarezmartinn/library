package com.practice.library.member.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;

public record CreateMemberRequest(
		@NotBlank(message = "El nombre no puede estar vacío")
		String name,
		@NotBlank(message = "El email es obligatorio")
		@Email(message = "El formato del email debe ser nombre@dominio")
		String email,
		@PastOrPresent(message = "La fecha de alta debe ser igual o anterior a la fecha actual")
		LocalDate registrationDate
) {}