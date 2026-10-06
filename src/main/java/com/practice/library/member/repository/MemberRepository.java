package com.practice.library.member.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practice.library.member.domain.Member;

public interface MemberRepository extends JpaRepository<Member, Long> {

	boolean existsByEmail(String email);
}
