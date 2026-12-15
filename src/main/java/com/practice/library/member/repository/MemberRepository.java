package com.practice.library.member.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.practice.library.member.domain.Member;
import com.practice.library.member.domain.MemberStatus;

public interface MemberRepository extends JpaRepository<Member, Long> {

	List<Member> findByStatusIs(String status);
	
	boolean existsByEmail(String email);
}
