package com.merida.tecnm.sistem_gym.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.util.List;

public class MembershipRequest {
    @NotNull(message = "El miembro es obligatorio")
    @Positive
    private Integer memberId;

    @NotNull(message = "El estado activo es obligatorio")
    private Boolean active;

    @NotNull(message = "El detalle es obligatorio")
    @Size(min = 1, max = 1, message = "La membresía debe contener exactamente un detalle")
    @Valid
    private List<@NotNull MembershipItemRequest> items;

    public Integer getMemberId() { return memberId; }
    public void setMemberId(Integer memberId) { this.memberId = memberId; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public List<MembershipItemRequest> getItems() { return items; }
    public void setItems(List<MembershipItemRequest> items) { this.items = items; }
}
