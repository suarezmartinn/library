package com.practice.library.book.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record UpdateBookRequest(
		@NotBlank String title,
		@NotBlank String author,
		@NotBlank String isbn,
		@Positive int totalCopies		
) {}