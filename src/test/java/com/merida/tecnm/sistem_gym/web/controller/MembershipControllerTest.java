package com.merida.tecnm.sistem_gym.web.controller;

import com.merida.tecnm.sistem_gym.domain.Member;
import com.merida.tecnm.sistem_gym.domain.Membership;
import com.merida.tecnm.sistem_gym.domain.MembershipItem;
import com.merida.tecnm.sistem_gym.domain.MembershipPlan;
import com.merida.tecnm.sistem_gym.domain.repository.MemberRepository;
import com.merida.tecnm.sistem_gym.domain.repository.MembershipPlanRepository;
import com.merida.tecnm.sistem_gym.domain.repository.MembershipRepository;
import com.merida.tecnm.sistem_gym.domain.service.MembershipService;
import com.merida.tecnm.sistem_gym.web.exception.ApiExceptionHandler;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Repository doubles verify the HTTP contract and rules, not database transactions or security.
class MembershipControllerTest {
    private MembershipRepository repository;
    private MemberRepository members;
    private MembershipPlanRepository plans;
    private MembershipPlan plan;
    private Member member;
    private MockMvc mvc;

    private static final String VALID_REQUEST = """
            {"memberId":1,"active":true,"items":[{"planId":2,"startDate":"2027-01-31"}]}
            """;

    @BeforeEach
    void setUp() {
        repository = mock(MembershipRepository.class);
        members = mock(MemberRepository.class);
        plans = mock(MembershipPlanRepository.class);
        member = new Member();
        member.setMemberId(1);
        member.setActive(true);
        plan = new MembershipPlan();
        plan.setPlanId(2);
        plan.setDurationMonths(1);
        plan.setPrice(new BigDecimal("450.25"));
        plan.setActive(true);
        when(members.getMember(1)).thenReturn(Optional.of(member));
        when(plans.getPlan(2)).thenReturn(Optional.of(plan));
        when(repository.save(any(Membership.class))).thenAnswer(invocation -> {
            Membership membership = invocation.getArgument(0);
            membership.setMembershipId(7);
            membership.getItems().get(0).setItemId(11);
            return membership;
        });
        var service = new MembershipService(repository, members, plans);
        mvc = MockMvcBuilders.standaloneSetup(new MembershipController(service))
                .setMessageConverters(new JacksonJsonHttpMessageConverter(JsonMapper.builder()
                        .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT).build()))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @ParameterizedTest
    @CsvSource({
            "2027-01-31, 1, 2027-02-28",
            "2028-01-31, 1, 2028-02-29",
            "2026-12-01, 3, 2027-03-01",
            "2026-12-01, 12, 2027-12-01"
    })
    void createCalculatesCalendarMonthsAndCopiesPrice(String start, int months, String end) throws Exception {
        plan.setDurationMonths(months);

        mvc.perform(post("/memberships").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST.replace("2027-01-31", start)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/memberships/7"))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].endDate").value(end))
                .andExpect(jsonPath("$.items[0].appliedPrice").value(450.25));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{\"memberId\":1,\"active\":true}",
            "{\"memberId\":1,\"active\":true,\"items\":[]}",
            "{\"memberId\":1,\"active\":true,\"items\":[null]}",
            "{\"memberId\":1,\"active\":true,\"items\":[{},{}]}",
            "{\"memberId\":1,\"active\":true,\"items\":[{}]}",
            "{\"memberId\":1,\"active\":true,\"items\":[{\"planId\":2}]}",
            "{\"memberId\":1,\"active\":true,\"items\":[{\"startDate\":\"2027-01-31\"}]}",
            "{\"memberId\":1,\"active\":true,\"items\":[{\"planId\":2,\"startDate\":\"bad-date\"}]}",
            "{\"memberId\":1,\"active\":true,\"items\":[{\"planId\":2,\"startDate\":\"2027-02-30\"}]}",
            "{\"memberId\":0,\"active\":true,\"items\":[{\"planId\":2,\"startDate\":\"2027-01-31\"}]}",
            "{\"memberId\":1.5,\"active\":true,\"items\":[{\"planId\":2,\"startDate\":\"2027-01-31\"}]}",
            "{\"memberId\":1,\"items\":[{\"planId\":2,\"startDate\":\"2027-01-31\"}]}"
    })
    void invalidRequestReturns400WithoutPersistence(String body) throws Exception {
        mvc.perform(post("/memberships").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        verifyNoInteractions(repository, members, plans);
    }

    @ParameterizedTest
    @ValueSource(strings = {"member", "plan"})
    void missingReferenceReturns404WithoutSaving(String reference) throws Exception {
        if (reference.equals("member")) {
            when(members.getMember(1)).thenReturn(Optional.empty());
        } else {
            when(plans.getPlan(2)).thenReturn(Optional.empty());
        }

        mvc.perform(post("/memberships").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isNotFound());
        verify(repository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"member", "plan"})
    void inactiveReferenceReturns409WithoutSaving(String reference) throws Exception {
        if (reference.equals("member")) {
            member.setActive(false);
        } else {
            plan.setActive(false);
        }

        mvc.perform(post("/memberships").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isConflict());
        verify(repository, never()).save(any());
    }

    @Test
    void updatePreservesContractPriceDatesAndIdentifiersWhenPlanIsUnchanged() throws Exception {
        Membership existing = existingMembership();
        when(repository.getMembership(7)).thenReturn(Optional.of(existing));
        plan.setPrice(new BigDecimal("999.00"));
        plan.setDurationMonths(12);

        mvc.perform(put("/memberships/7").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST.replace("true", "false")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.items[0].itemId").value(11))
                .andExpect(jsonPath("$.items[0].appliedPrice").value(450.25))
                .andExpect(jsonPath("$.items[0].endDate").value("2027-02-28"));
        var saved = ArgumentCaptor.forClass(Membership.class);
        verify(repository).save(saved.capture());
        assertEquals(existing.getRegisteredAt(), saved.getValue().getRegisteredAt());
        assertEquals(7, saved.getValue().getMembershipId());
    }

    @Test
    void changingPlanUsesItsCurrentPriceAndDuration() throws Exception {
        when(repository.getMembership(7)).thenReturn(Optional.of(existingMembership()));
        plan.setPlanId(3);
        plan.setPrice(new BigDecimal("1200.00"));
        plan.setDurationMonths(3);
        when(plans.getPlan(3)).thenReturn(Optional.of(plan));

        mvc.perform(put("/memberships/7").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_REQUEST.replace("\"planId\":2", "\"planId\":3")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].planId").value(3))
                .andExpect(jsonPath("$.items[0].appliedPrice").value(1200.0))
                .andExpect(jsonPath("$.items[0].endDate").value("2027-04-30"));
    }

    @Test
    void updatingMissingMembershipDoesNotCreateOne() throws Exception {
        when(repository.getMembership(999)).thenReturn(Optional.empty());

        mvc.perform(put("/memberships/999").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isNotFound());
        verify(repository, never()).save(any());
        verifyNoInteractions(members, plans);
    }

    @Test
    void deleteExistingMembershipReturns204() throws Exception {
        when(repository.getMembership(7)).thenReturn(Optional.of(existingMembership()));

        mvc.perform(delete("/memberships/7"))
                .andExpect(status().isNoContent()).andExpect(content().string(""));
        verify(repository).delete(7);
    }

    private Membership existingMembership() {
        MembershipItem item = new MembershipItem();
        item.setItemId(11);
        item.setPlanId(2);
        item.setStartDate(LocalDate.of(2027, 1, 31));
        item.setEndDate(LocalDate.of(2027, 2, 28));
        item.setAppliedPrice(new BigDecimal("450.25"));
        Membership membership = new Membership();
        membership.setMembershipId(7);
        membership.setMemberId(1);
        membership.setRegisteredAt(LocalDateTime.of(2026, 11, 30, 0, 0));
        membership.setActive(true);
        membership.setItems(List.of(item));
        return membership;
    }
}
