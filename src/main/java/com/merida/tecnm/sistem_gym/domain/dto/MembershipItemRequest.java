package com.merida.tecnm.sistem_gym.domain.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

public class MembershipItemRequest {
    @NotNull(message = "El plan es obligatorio")
    @Positive
    private Integer planId;

    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate startDate;

    public Integer getPlanId() { return planId; }
    public void setPlanId(Integer planId) { this.planId = planId; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
}
