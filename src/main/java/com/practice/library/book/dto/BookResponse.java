package com.practice.library.book.dto;

public record BookResponse(
		Long id, 
		String title, 
		String author, 
		String isbn, 
		int totalCopies, 
		int availableCopies,
		boolean deleted
) {}
