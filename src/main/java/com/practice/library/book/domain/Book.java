package com.practice.library.book.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
public class Book {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	@Column(nullable = false)
	private String title;
	@Column(nullable = false)
	private String author;
	@Column(unique = true, nullable = false)
	private String isbn;
	@Column(nullable = false)
	private int totalCopies;
	@Column(nullable = false)
	private int availableCopies;
	@Column(nullable = false)
	private boolean deleted = false;
	
	public Book() {}
	public Book(long id, String title, String author, String isbn, int totalCopies) {
		this.id = id;
		this.title = title;
		this.author = author;
		this.isbn = isbn;
		this.totalCopies = totalCopies;
	}
	
	public long getId() {
		return id;
	}	
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getAuthor() {
		return author;
	}
	public void setAuthor(String author) {
		this.author = author;
	}
	public String getIsbn() {
		return isbn;
	}
	public void setIsbn(String isbn) {
		this.isbn = isbn;
	}
	public int getTotalCopies() {
		return totalCopies;
	}
	public void setTotalCopies(int totalCopies) {
		this.totalCopies = totalCopies;
	}
	public int getAvailableCopies() {
		return availableCopies;
	}
	public void setAvailableCopies(int availableCopies) {
		this.availableCopies = availableCopies;
	}
	
	public boolean hasAvailableCopies() {
		return availableCopies > 0;
	}
	public boolean canReturnCopy() {
		return this.availableCopies < this.totalCopies;
	}
	public void returnCopy() {
		this.availableCopies++;
	}	
	public void loanCopy() {
		this.availableCopies--;
	}
	public void updateAvailableCopies(int newTotal) {
		this.availableCopies = this.getAvailableCopies() + (newTotal - this.getTotalCopies());
	}
	public void delete() {
		this.deleted = true;
	}
	public void undelete() {
		this.deleted = false;
	}
	public boolean isDeleted() {
		return deleted == true;
	}
	public int getLoanedCopies() {
		return totalCopies - availableCopies;
	}
}
