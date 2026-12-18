package com.practice.library.loan.domain;

import java.time.LocalDate;

import com.practice.library.book.domain.Book;
import com.practice.library.member.domain.Member;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "loans")
public class Loan {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	@Column(nullable = false)
	private LocalDate loanDate;
	@Column(nullable = false)
	private LocalDate expectedReturnDate;
	private LocalDate actualReturnDate;
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private LoanStatus status;
	
	@ManyToOne
	private Member member;
	@ManyToOne
	private Book book;
	
	public Loan() {}
	public Loan(long id, Member member, Book book) {
		this.id = id;
		this.member = member;
		this.book = book;
	}
	public Loan(long id, LocalDate loanDate, LocalDate expectedReturnDate, LoanStatus status,
			Member member, Book book) {
		this.id = id;
		this.loanDate = loanDate;
		this.expectedReturnDate = expectedReturnDate;
		this.status = status;
		this.member = member;
		this.book = book;
	}
	public Loan(long id, LocalDate loanDate, LocalDate expectedReturnDate, LocalDate actualReturnDate,
			LoanStatus status, Member member, Book book) {
		this.id = id;
		this.loanDate = loanDate;
		this.expectedReturnDate = expectedReturnDate;
		this.actualReturnDate = actualReturnDate;
		this.status = status;
		this.member = member;
		this.book = book;
	}
	
	public long getId() {
		return id;
	}
	public LocalDate getLoanDate() {
		return loanDate;
	}
	public void setLoanDate(LocalDate loanDate) {
		this.loanDate = loanDate;
	}
	public LocalDate getExpectedReturnDate() {
		return expectedReturnDate;
	}
	public void setExpectedReturnDate(LocalDate expectedReturnDate) {
		this.expectedReturnDate = expectedReturnDate;
	}
	public LocalDate getActualReturnDate() {
		return actualReturnDate;
	}
	public void setActualReturnDate(LocalDate actualReturnDate) {
		this.actualReturnDate = actualReturnDate;
	}
	public LoanStatus getStatus() {
		return status;
	}
	public void setStatus(LoanStatus status) {
		this.status = status;
	}
	public void setMember(Member member) {
		this.member = member;
	}
	public Member getMember() {
		return member;
	}
	public void setBook(Book book) {
		this.book = book;
	}
	public Book getBook() {
		return book;
	}
	
	public void markAsReturned() {
		status = LoanStatus.RETURNED;
	}
	public void markAsOverdue() {
		status = LoanStatus.OVERDUE;
	}
	public void markAsActive() {
		status = LoanStatus.ACTIVE;
	}
}
