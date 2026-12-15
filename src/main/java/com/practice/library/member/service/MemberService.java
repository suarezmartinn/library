package com.practice.library.member.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.practice.library.common.exception.BusinessRuleException;
import com.practice.library.common.exception.ResourceNotFoundException;
import com.practice.library.member.domain.Member;
import com.practice.library.member.domain.MemberStatus;
import com.practice.library.member.dto.MemberMapper;
import com.practice.library.member.dto.UpdateMemberRequest;
import com.practice.library.member.repository.MemberRepository;
import com.practice.library.loan.domain.LoanStatus;
import com.practice.library.loan.repository.LoanRepository;

@Service
public class MemberService {

	private final MemberRepository memberRepository;
	private final MemberMapper memberMapper;
	private final LoanRepository loanRepository;
	
	public MemberService(MemberRepository memberRepository, MemberMapper memberMapper, LoanRepository loanRepository) {
		this.memberRepository = memberRepository;
		this.memberMapper = memberMapper;
		this.loanRepository = loanRepository;
	}
	
	public Member create(Member newMember) {

		assertEmailAvailable(newMember.getEmail());
		
		return memberRepository.save(newMember);
	}
	
	public Member update(long id, UpdateMemberRequest request) {
		
		Member memberInDb = get(id);
		
		if(memberInDb.getEmail() != request.email()) {
			assertEmailAvailable(request.email());
		}
		
		memberMapper.updateMember(memberInDb, request);
		
		return memberRepository.save(memberInDb);
	}
	
	public Member get(long id) {
		
		Member member = findOrThrow(id);
		if(!member.isActive())
			throw new BusinessRuleException("member.not.active", null);
		
		return member;
	}
	
	public List<Member> getAll() {
		return memberRepository.findByStatusIs(MemberStatus.ACTIVE.name());
	}

	public Member activate(long id) {
		
		Member memberInDb = findOrThrow(id);
		if(memberInDb.isActive())
			throw new BusinessRuleException("member.already.active", null);
		memberInDb.activate();
		
		return memberRepository.save(memberInDb);
	}

	public Member suspend(long id) {
		
		Member memberInDb = findOrThrow(id);
		if(!memberInDb.isActive())
			throw new BusinessRuleException("member.already.suspended", List.of(memberInDb.getName(), memberInDb.getId().toString()));
		if(loanRepository.existsByMemberAndStatusIn(memberInDb, LoanStatus.UNRETURNED))
			throw new BusinessRuleException("member.cant.delete", List.of(memberInDb.getName(), memberInDb.getId().toString()));
			
		memberInDb.suspend();
		
		return memberRepository.save(memberInDb);
	}
	
	private void assertEmailAvailable(String email) {
		if(memberRepository.existsByEmail(email)) {
			throw new BusinessRuleException("member.already.exists", List.of(email));
		}
	}
	
	private Member findOrThrow(long id) {
		return memberRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("member.not.exists", null));
	}
}
