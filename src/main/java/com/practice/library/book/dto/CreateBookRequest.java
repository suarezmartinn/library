package com.practice.library.book.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateBookRequest(
		@NotBlank(message = "El titulo es obligatorio")
		String title,
		@NotBlank(message = "El autor es obligatorio")
		String author,
		@NotBlank(message = "El codigo ISBN es obligatorio")
		String isbn,
		@Positive(message = "La cantidad de ejemplares debe ser mayor a 0")
		int totalCopies
) {}
