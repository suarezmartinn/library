package com.practice.library.member.domain;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "members")
public class Member {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	@Column(nullable = false)
	private String name;
	@Column(unique = true, nullable = false)
	private String email;
	@Column(nullable = false)
	private LocalDate registrationDate;
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	private MemberStatus status;
	
	public Member() {}
	public Member(long id, String name, String email, LocalDate registrationDate, MemberStatus status) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.registrationDate = registrationDate;
		this.status = status;
	}

	public long getId() {
		return id;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public LocalDate getRegistrationDate() {
		return registrationDate;
	}
	public void setRegistrationDate(LocalDate registrationDate) {
		this.registrationDate = registrationDate;
	}
	public MemberStatus getStatus() {
		return status;
	}
	public void setStatus(MemberStatus status) {
		this.status = status;
	}
	
	public boolean isActive() {
		return status == MemberStatus.ACTIVE;
	}
	public void suspend() {
		status = MemberStatus.SUSPENDED;
	}
	public void activate() {
		status = MemberStatus.ACTIVE;
	}
}
