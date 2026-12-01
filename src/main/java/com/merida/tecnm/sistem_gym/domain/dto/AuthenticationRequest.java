package com.merida.tecnm.sistem_gym.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthenticationRequest {
    @NotBlank
    @Size(max = 60)
    private String username;

    @NotBlank
    @Size(max = 72)
    @Schema(accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
