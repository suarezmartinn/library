package com.practice.library.book.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CreateBookRequest(
		@NotBlank(message = "{book.missing.title}")
		String title,
		@NotBlank(message = "{book.missing.author}")
		String author,
		@NotBlank(message = "{book.missing.isbn}")
		String isbn,
		@Positive(message = "{book.negative.copies}")
		int totalCopies
) {}
