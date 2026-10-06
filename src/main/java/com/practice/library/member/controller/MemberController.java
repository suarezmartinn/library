package com.practice.library.member.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.practice.library.common.exception.BusinessRuleException;
import com.practice.library.common.exception.ResourceNotFoundException;
import com.practice.library.member.domain.Member;
import com.practice.library.member.dto.CreateMemberRequest;
import com.practice.library.member.dto.MemberMapper;
import com.practice.library.member.dto.MemberResponse;
import com.practice.library.member.dto.UpdateMemberRequest;
import com.practice.library.member.service.MemberService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/members")
public class MemberController {
	
	private final MemberService memberService;
	private final MemberMapper memberMapper;
	
	public MemberController(MemberService memberService, MemberMapper memberMapper) {
		this.memberService = memberService;
		this.memberMapper = memberMapper;
	}
	
	@PostMapping("/create")
	public MemberResponse create(@Valid @RequestBody CreateMemberRequest request)
			throws BusinessRuleException {
		Member newMember = memberMapper.toEntity(request);
		Member saved = memberService.create(newMember);
		
		return memberMapper.toResponse(saved);
	}
	
	@PutMapping("/update/{id}")
	public MemberResponse update(@PathVariable Long id, @Valid @RequestBody UpdateMemberRequest request)
			throws ResourceNotFoundException {
		
		Member updated = memberService.update(id, request);
		return memberMapper.toResponse(updated);
	}
	
	@GetMapping("/get/{id}")
	public MemberResponse get(@PathVariable Long id)
			throws ResourceNotFoundException {
		
		Member memberInDb = memberService.get(id);
		return memberMapper.toResponse(memberInDb);
	}
	
	@GetMapping("/getAll")
	public List<Member> getAll() {
		return memberService.getAll();
	}
	
	@PostMapping("/activate/{id}")
	public MemberResponse activate(@PathVariable Long id)
			throws ResourceNotFoundException {
		
		Member activatedMember = memberService.activate(id);
		return memberMapper.toResponse(activatedMember);
	}
	
	@PostMapping("/suspend/{id}")
	public MemberResponse suspend(@PathVariable Long id)
			throws ResourceNotFoundException, BusinessRuleException {
		
		Member suspendedMember = memberService.suspend(id);
		return memberMapper.toResponse(suspendedMember);
	}
}
