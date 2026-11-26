package com.practice.library.member.controller;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.practice.library.member.domain.Member;
import com.practice.library.member.domain.MemberStatus;
import com.practice.library.member.dto.CreateMemberRequest;
import com.practice.library.member.dto.MemberMapper;
import com.practice.library.member.dto.MemberResponse;
import com.practice.library.member.dto.UpdateMemberRequest;
import com.practice.library.member.service.MemberService;
import com.practice.library.support.MemberMother;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(MemberController.class)

public class MemberControllerTest {

	@Autowired
	MockMvc mockMvc;
	@Autowired
	ObjectMapper objectMapper;
	@MockitoBean
	MemberService memberService;
	@MockitoBean
	MemberMapper memberMapper;
	
	@Test
	public void createMember_Returns201_WithCreatedMember() throws Exception {
		
		Member member = MemberMother.anActiveMember();
		CreateMemberRequest request = MemberMother.aCreateMemberRequest();
		MemberResponse response = MemberMother.anActiveMemberResponse();
		
		Mockito.when(memberMapper.toEntity(request)).thenReturn(member);
		Mockito.when(memberService.create(member)).thenReturn(member);
		Mockito.when(memberMapper.toResponse(member)).thenReturn(response);
		
		mockMvc.perform(post("/members")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsBytes(request)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.keys()", containsInAnyOrder("id", "name", "email", "registrationDate", "status")))
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.registrationDate").value("2026-07-01"));
	}
	
	@Test
	public void updateMember_Returns200_WithUpdatedMember() throws Exception {
		
		Member member = MemberMother.anActiveMember();
		UpdateMemberRequest request = new UpdateMemberRequest("Juan Martin", "martin123@sanlorenzo.com");
		MemberResponse response = new MemberResponse(1L, "Juan Martin", 
				"martin123@sanlorenzo.com", LocalDate.of(2026, 7, 1), MemberStatus.ACTIVE);
		
		Mockito.when(memberService.update(1L, request)).thenReturn(member);
		Mockito.when(memberMapper.toResponse(member)).thenReturn(response);
		
		mockMvc.perform(put("/members/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsBytes(request)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.name").value("Juan Martin"))
			.andExpect(jsonPath("$.email").value("martin123@sanlorenzo.com"))
			.andExpect(jsonPath("$.registrationDate").value("2026-07-01"))
			.andExpect(jsonPath("$.status").value("ACTIVE"));
		
		verify(memberService).update(1L, request);
	}
	
	@Test
	public void getMember_returns200_withMember() throws Exception {
		
		Member member = MemberMother.anActiveMember();
		MemberResponse response = MemberMother.anActiveMemberResponse();
		
		Mockito.when(memberService.get(1L)).thenReturn(member);
		Mockito.when(memberMapper.toResponse(member)).thenReturn(response);
		
		mockMvc.perform(get("/members/1")
				.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id", is(1)))
			.andExpect(jsonPath("$.name", is("Martin")));
	}
	
	@Test
	public void getAllMembers_returns200_withMembers() throws Exception {
		
		List<Member> membersList = MemberMother.aMemberList();
		List<MemberResponse> responseList = MemberMother.aMemberResponseList();
		
		Mockito.when(memberService.getAll()).thenReturn(membersList);
		Mockito.when(memberMapper.toListResponse(membersList)).thenReturn(responseList);
		
		mockMvc.perform(get("/members").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[1].id").value(14))
			.andExpect(jsonPath("$[0].email").value("martin123@sanlorenzo.com"))
			.andExpect(jsonPath("$[1].status").value("SUSPENDED"));
	}
	
	@Test
	public void suspendMember_returns200_withSuspendedMember() throws Exception {
		
		Member member = MemberMother.anActiveMember();
		MemberResponse response = MemberMother.aSuspendedMemberResponse();
		
		Mockito.when(memberService.suspend(1L)).thenReturn(member);
		Mockito.when(memberMapper.toResponse(member)).thenReturn(response);
		
		mockMvc.perform(post("/members/1/suspend").accept(MediaType.APPLICATION_JSON))
		.andExpect(status().isOk())
		.andExpect(jsonPath("$.status", is("SUSPENDED")));
		
		verify(memberService).suspend(1L);
	}
	
	@Test
	public void activateMember_returns200_withActiveMember() throws Exception {
		Member member = MemberMother.aSuspendedMember();
		MemberResponse response = MemberMother.anActiveMemberResponse();
		
		Mockito.when(memberService.activate(14L)).thenReturn(member);
		Mockito.when(memberMapper.toResponse(member)).thenReturn(response);
		
		mockMvc.perform(post("/members/14/activate").accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("ACTIVE"));
		
		verify(memberService).activate(14L);
	}
	
	@Test
	public void createMember_withoutNameWrongEmailAndWrongDate_returns400() throws Exception {
		
		mockMvc.perform(post("/members")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsBytes(new CreateMemberRequest(
						"", "email-invalido", LocalDate.now().plusDays(1)))))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.title").value("Validation failed"))
			.andExpect(jsonPath("$.type").value("/errors/not-valid"))
			.andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("name", "email", "registrationDate")))
			.andExpect(jsonPath("$.errors[?(@.field == 'name')].message")
					.value("El nombre no puede estar vacío."));
		
		verifyNoInteractions(memberService);
	}
	
	@Test
	public void updateMember_withoutNameAndWrongEmail_returns400() throws Exception {
		
		mockMvc.perform(put("/members/1")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\": \"\", \"email\": \"email-invalido\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("name", "email")))
			.andExpect(jsonPath("$.errors[?(@.field == 'email')].message")
					.value("El formato del email debe ser nombre@dominio."));
		
		verifyNoInteractions(memberService);
	}
}
