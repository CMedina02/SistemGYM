package com.merida.tecnm.sistem_gym.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class Member {
    @Schema(accessMode = Schema.AccessMode.READ_ONLY)
    private Integer memberId;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 80)
    private String firstName;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 120)
    private String lastName;

    @Email(message = "El correo no es válido")
    @Size(max = 150)
    private String email;

    @Size(max = 20)
    private String phone;

    @NotNull(message = "El estado activo es obligatorio")
    private Boolean active;

    public Integer getMemberId() { return memberId; }
    public void setMemberId(Integer memberId) { this.memberId = memberId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
