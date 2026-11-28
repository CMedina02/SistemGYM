package com.merida.tecnm.sistem_gym.web.controller;

import com.merida.tecnm.sistem_gym.domain.Member;
import com.merida.tecnm.sistem_gym.domain.repository.MemberRepository;
import com.merida.tecnm.sistem_gym.domain.service.MemberService;
import com.merida.tecnm.sistem_gym.web.exception.ApiExceptionHandler;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MemberControllerTest {
    private MemberRepository repository;
    private MockMvc mvc;

    private static final String VALID_MEMBER = """
            {"firstName":"Ana","lastName":"Pérez","email":"ana@example.com","active":true}
            """;

    @BeforeEach
    void setUp() {
        repository = mock(MemberRepository.class);
        mvc = MockMvcBuilders.standaloneSetup(new MemberController(new MemberService(repository)))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void createGeneratesIdInsteadOfTrustingClientId() throws Exception {
        when(repository.save(any(Member.class))).thenAnswer(invocation -> {
            Member member = invocation.getArgument(0);
            assertNull(member.getMemberId());
            member.setMemberId(9);
            return member;
        });

        mvc.perform(post("/members").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_MEMBER.replace("{", "{\"memberId\":42,")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/members/9"))
                .andExpect(jsonPath("$.memberId").value(9));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{\"firstName\":\"Ana\",\"lastName\":\"Pérez\"}",
            "{\"firstName\":\" \",\"lastName\":\"Pérez\",\"active\":true}",
            "{\"firstName\":\"Ana\",\"lastName\":\"Pérez\",\"active\":true,\"email\":\"incorrecto\"}",
            "{\"firstName\":\"Ana\",\"lastName\":\"Pérez\",\"active\":{}}",
            "{"
    })
    void invalidBodyReturns400WithoutSaving(String body) throws Exception {
        mvc.perform(post("/members").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/members"));
        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "0", "-1", "99999999999999999"})
    void invalidIdReturns400(String id) throws Exception {
        mvc.perform(get("/members/" + id))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
        verifyNoInteractions(repository);
    }

    @Test
    void updateMissingMemberReturns404InsteadOfCreating() throws Exception {
        when(repository.getMember(999)).thenReturn(Optional.empty());

        mvc.perform(put("/members/999").contentType(MediaType.APPLICATION_JSON).content(VALID_MEMBER))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Miembro no encontrado"));
        verify(repository, never()).save(any());
    }

    @Test
    void updateUsesPathIdAndAllowsDeactivation() throws Exception {
        when(repository.getMember(1)).thenReturn(Optional.of(new Member()));
        when(repository.save(any(Member.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mvc.perform(put("/members/1").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_MEMBER.replace("true", "false")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.memberId").value(1))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void referencedMemberReturns409WithoutLeakingDatabaseError() throws Exception {
        when(repository.getMember(1)).thenReturn(Optional.of(new Member()));
        doThrow(new DataIntegrityViolationException("private SQL details")).when(repository).delete(1);

        mvc.perform(delete("/members/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(
                        "La operación entra en conflicto con datos existentes o registros relacionados"));
    }

    @Test
    void deleteExistingMemberReturns204() throws Exception {
        when(repository.getMember(1)).thenReturn(Optional.of(new Member()));

        mvc.perform(delete("/members/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(repository).delete(1);
    }
}
