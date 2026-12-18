package com.practice.library.member.dto;

import com.practice.library.member.domain.Member;
import com.practice.library.member.domain.MemberStatus;
import com.practice.library.support.MemberMother;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MemberMapperTest {

    private final MemberMapper mapper = new MemberMapper();

    @Test
    void toEntity_trimsFieldsAndDefaultsStatusToActive() {
        CreateMemberRequest request = new CreateMemberRequest("  Martin  ", "  MARTIN@TEST.COM  ", LocalDate.of(2026, 7, 1));

        Member member = mapper.toEntity(request);

        assertEquals("Martin", member.getName());
        assertEquals("martin@test.com", member.getEmail());
        assertEquals(MemberStatus.ACTIVE, member.getStatus());
        assertEquals(LocalDate.of(2026, 7, 1), member.getRegistrationDate());
    }

    @Test
    void toEntity_usesCurrentDateWhenRegistrationDateIsNull() {
        CreateMemberRequest request = new CreateMemberRequest("Martin", "martin@test.com", null);

        Member member = mapper.toEntity(request);

        assertNotNull(member.getRegistrationDate());
        assertEquals(LocalDate.now(), member.getRegistrationDate());
    }

    @Test
    void toResponse_mapsAllFields() {
        Member member = MemberMother.anActiveMember();

        MemberResponse response = mapper.toResponse(member);

        assertEquals(member.getId(), response.id());
        assertEquals(member.getName(), response.name());
        assertEquals(member.getEmail(), response.email());
        assertEquals(member.getRegistrationDate(), response.registrationDate());
        assertEquals(member.getStatus(), response.status());
    }

    @Test
    void toListResponse_mapsEachMember() {
        List<Member> members = MemberMother.aMemberList();

        List<MemberResponse> responses = mapper.toListResponse(members);

        assertEquals(members.size(), responses.size());
        assertEquals(members.get(0).getName(), responses.get(0).name());
        assertEquals(members.get(1).getName(), responses.get(1).name());
    }

    @Test
    void updateMember_trimsAndNormalizesEmail() {
        Member member = MemberMother.anActiveMember();
        UpdateMemberRequest request = new UpdateMemberRequest("  New Name  ", "  NEWEMAIL@TEST.COM  ");

        mapper.updateMember(member, request);

        assertEquals("New Name", member.getName());
        assertEquals("newemail@test.com", member.getEmail());
    }
}