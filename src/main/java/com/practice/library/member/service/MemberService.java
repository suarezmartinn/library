package com.practice.library.member.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.practice.library.common.exception.BusinessRuleException;
import com.practice.library.common.exception.ResourceNotFoundException;
import com.practice.library.member.domain.Member;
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
		
		if(!memberInDb.isActive())
			throw new BusinessRuleException("member.not.active", null);
		if(!memberInDb.getEmail().equals(request.email().trim().toLowerCase())) {
			assertEmailAvailable(request.email().trim().toLowerCase());
		}
		
		memberMapper.updateMember(memberInDb, request);
		
		return memberRepository.save(memberInDb);
	}
	
	public Member get(long id) {
		
		return memberRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("member.not.exists", null));
	}
	
	public List<Member> getAll() {
		return memberRepository.findAll();
	}

	public Member activate(long id) {
		
		Member memberInDb = get(id);
		if(memberInDb.isActive())
			throw new BusinessRuleException("member.already.active", null);
		memberInDb.activate();
		
		return memberRepository.save(memberInDb);
	}

	public Member suspend(long id) {
		
		Member memberInDb = get(id);
		if(!memberInDb.isActive())
			throw new BusinessRuleException("member.already.suspended", List.of(memberInDb.getName(), String.valueOf(memberInDb.getId())));
		if(loanRepository.existsByMemberAndStatusIn(memberInDb, LoanStatus.UNRETURNED))
			throw new BusinessRuleException("member.cant.delete", List.of(memberInDb.getName(), String.valueOf(memberInDb.getId())));
			
		memberInDb.suspend();
		
		return memberRepository.save(memberInDb);
	}
	
	private void assertEmailAvailable(String email) {
		if(memberRepository.existsByEmail(email)) {
			throw new BusinessRuleException("member.already.exists", List.of(email));
		}
	}
}
