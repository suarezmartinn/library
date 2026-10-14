package com.practice.library.member.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
	
	@PostMapping
	public ResponseEntity<MemberResponse> create(@Valid @RequestBody CreateMemberRequest request) {
		
		Member newMember = memberMapper.toEntity(request);
		Member saved = memberService.create(newMember);
		
		return ResponseEntity.status(HttpStatus.CREATED).body(memberMapper.toResponse(saved));
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<MemberResponse> update(@PathVariable Long id, @Valid @RequestBody UpdateMemberRequest request) {
		
		Member updated = memberService.update(id, request);
		return ResponseEntity.ok(memberMapper.toResponse(updated));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<MemberResponse> get(@PathVariable Long id) {
		
		Member memberInDb = memberService.get(id);
		return ResponseEntity.ok(memberMapper.toResponse(memberInDb));
	}
	
	@GetMapping
	public ResponseEntity<List<MemberResponse>> getAll() {
		
		return ResponseEntity.ok(memberMapper.toListResponse(memberService.getAll()));
	}
	
	@PostMapping("/{id}/activate")
	public ResponseEntity<MemberResponse> activate(@PathVariable Long id) {
		
		Member activatedMember = memberService.activate(id);
		return ResponseEntity.ok(memberMapper.toResponse(activatedMember));
	}
	
	@PostMapping("/{id}/suspend")
	public ResponseEntity<MemberResponse> suspend(@PathVariable Long id) {
		
		Member suspendedMember = memberService.suspend(id);
		return ResponseEntity.ok(memberMapper.toResponse(suspendedMember));
	}
}
