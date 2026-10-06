package com.practice.library.member.service;

import java.util.List;

import com.practice.library.common.exception.BusinessRuleException;
import com.practice.library.common.exception.ResourceNotFoundException;
import com.practice.library.loan.service.LoanService;
import com.practice.library.member.domain.Member;
import com.practice.library.member.dto.MemberMapper;
import com.practice.library.member.dto.UpdateMemberRequest;
import com.practice.library.member.repository.MemberRepository;

public class MemberService {

	private final MemberRepository memberRepository;
	private final MemberMapper memberMapper;
	private final LoanService loanService;
	
	public MemberService(MemberRepository memberRepository, MemberMapper memberMapper, LoanService loanService) {
		this.memberRepository = memberRepository;
		this.memberMapper = memberMapper;
		this.loanService = loanService;
	}
	
	public Member create(Member newMember)
			throws BusinessRuleException {

		if(memberRepository.existsByEmail(newMember.getEmail()))
			throw new BusinessRuleException("Ya existe un socio con el email: " + newMember.getEmail());
		
		return memberRepository.save(newMember);
	}
	
	public Member update(Long id, UpdateMemberRequest request)
			throws ResourceNotFoundException {
		
		Member memberInDb = memberRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Socio inexistente."));
		memberMapper.updateMember(memberInDb, request);
		
		return memberRepository.save(memberInDb);
	}
	
	public Member get(Long id)
			throws ResourceNotFoundException {
		
		return memberRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Socio inexistente."));
	}
	
	public List<Member> getAll() {
		return memberRepository.findAll();
	}
	
	public Member activate(Long id)
			throws ResourceNotFoundException {
		
		Member memberInDb = memberRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Socio inexistente."));		
		memberInDb.activate();
		
		return memberRepository.save(memberInDb);
	}
	
	public Member suspend(Long id)
			throws ResourceNotFoundException, BusinessRuleException {
		
		Member memberInDb = memberRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Socio inexistente."));		
		if(loanService.hasActiveLoans(memberInDb))
			throw new BusinessRuleException("No se puede dar de baja un socio con préstamos activos.");
			
		memberInDb.suspend();
		
		return memberRepository.save(memberInDb);
	}
	
	public boolean isActive(Member member) {
		return member.isActive();
	}
}
