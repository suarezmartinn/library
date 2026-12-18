package com.practice.library.member.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MemberTest {

    @Test
    void isActive_returnsTrueWhenStatusIsActive() {
        Member member = new Member(1L, "Name", "email@test.com", null, MemberStatus.ACTIVE);

        assertTrue(member.isActive());
    }

    @Test
    void isActive_returnsFalseWhenStatusIsSuspended() {
        Member member = new Member(1L, "Name", "email@test.com", null, MemberStatus.SUSPENDED);

        assertFalse(member.isActive());
    }

    @Test
    void suspend_changesStatusToSuspended() {
        Member member = new Member(1L, "Name", "email@test.com", null, MemberStatus.ACTIVE);

        member.suspend();

        assertEquals(MemberStatus.SUSPENDED, member.getStatus());
    }

    @Test
    void activate_changesStatusToActive() {
        Member member = new Member(1L, "Name", "email@test.com", null, MemberStatus.SUSPENDED);

        member.activate();

        assertEquals(MemberStatus.ACTIVE, member.getStatus());
    }
}