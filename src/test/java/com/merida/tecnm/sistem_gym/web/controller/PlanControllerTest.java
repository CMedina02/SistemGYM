package com.merida.tecnm.sistem_gym.web.controller;

import com.merida.tecnm.sistem_gym.domain.MembershipPlan;
import com.merida.tecnm.sistem_gym.domain.repository.MembershipPlanRepository;
import com.merida.tecnm.sistem_gym.domain.service.MembershipPlanService;
import com.merida.tecnm.sistem_gym.web.exception.ApiExceptionHandler;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// HTTP and service tests with a simulated repository; PostgreSQL and security are checked separately.
class PlanControllerTest {
    private MembershipPlanRepository repository;
    private MockMvc mvc;

    private static final String VALID_PLAN = """
            {"name":"Mensual","durationMonths":1,"price":450.25,"active":true}
            """;

    @BeforeEach
    void setUp() {
        repository = mock(MembershipPlanRepository.class);
        mvc = MockMvcBuilders.standaloneSetup(new PlanController(new MembershipPlanService(repository)))
                .setMessageConverters(new JacksonJsonHttpMessageConverter(JsonMapper.builder()
                        .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT).build()))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void createGeneratesIdAndPreservesPrice() throws Exception {
        when(repository.save(any(MembershipPlan.class))).thenAnswer(invocation -> {
            MembershipPlan plan = invocation.getArgument(0);
            assertNull(plan.getPlanId());
            plan.setPlanId(3);
            return plan;
        });

        mvc.perform(post("/plans").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PLAN.replace("{", "{\"planId\":999,")))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/plans/3"))
                .andExpect(jsonPath("$.planId").value(3))
                .andExpect(jsonPath("$.price").value(450.25));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{}",
            "{\"name\":\"Mensual\",\"durationMonths\":1,\"price\":450}",
            "{\"name\":\" \",\"durationMonths\":1,\"price\":450,\"active\":true}",
            "{\"name\":\"Mensual\",\"price\":450,\"active\":true}",
            "{\"name\":\"Mensual\",\"durationMonths\":0,\"price\":450,\"active\":true}",
            "{\"name\":\"Mensual\",\"durationMonths\":-1,\"price\":450,\"active\":true}",
            "{\"name\":\"Mensual\",\"durationMonths\":1.5,\"price\":450,\"active\":true}",
            "{\"name\":\"Mensual\",\"durationMonths\":\"abc\",\"price\":450,\"active\":true}",
            "{\"name\":\"Mensual\",\"durationMonths\":1,\"active\":true}",
            "{\"name\":\"Mensual\",\"durationMonths\":1,\"price\":0,\"active\":true}",
            "{\"name\":\"Mensual\",\"durationMonths\":1,\"price\":-1,\"active\":true}",
            "{\"name\":\"Mensual\",\"durationMonths\":1,\"price\":450.123,\"active\":true}",
            "{\"name\":\"Mensual\",\"durationMonths\":1,\"price\":100000000,\"active\":true}",
            "{"
    })
    void invalidBodyReturns400WithoutSaving(String body) throws Exception {
        mvc.perform(post("/plans").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/plans"));
        verifyNoInteractions(repository);
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "0", "-1", "99999999999999999"})
    void invalidIdReturns400(String id) throws Exception {
        mvc.perform(get("/plans/" + id)).andExpect(status().isBadRequest());
        verifyNoInteractions(repository);
    }

    @Test
    void updateMissingPlanReturns404InsteadOfCreating() throws Exception {
        when(repository.getPlan(999)).thenReturn(Optional.empty());

        mvc.perform(put("/plans/999").contentType(MediaType.APPLICATION_JSON).content(VALID_PLAN))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Plan no encontrado"));
        verify(repository, never()).save(any());
    }

    @Test
    void updateUsesPathIdAndAllowsDeactivation() throws Exception {
        when(repository.getPlan(1)).thenReturn(Optional.of(new MembershipPlan()));
        when(repository.save(any(MembershipPlan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mvc.perform(put("/plans/1").contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_PLAN.replace("true", "false").replace("{", "{\"planId\":999,")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planId").value(1))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void duplicateNameReturns409() throws Exception {
        when(repository.save(any(MembershipPlan.class)))
                .thenThrow(new DataIntegrityViolationException("private SQL details"));

        mvc.perform(post("/plans").contentType(MediaType.APPLICATION_JSON).content(VALID_PLAN))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void referencedPlanReturns409() throws Exception {
        when(repository.getPlan(1)).thenReturn(Optional.of(new MembershipPlan()));
        doThrow(new DataIntegrityViolationException("private SQL details")).when(repository).delete(1);

        mvc.perform(delete("/plans/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "La operación entra en conflicto con datos existentes o registros relacionados"));
    }

    @Test
    void deleteExistingPlanReturns204() throws Exception {
        when(repository.getPlan(1)).thenReturn(Optional.of(new MembershipPlan()));

        mvc.perform(delete("/plans/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
        verify(repository).delete(1);
    }
}
