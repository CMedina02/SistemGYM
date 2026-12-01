package com.merida.tecnm.sistem_gym.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class UserAccount {
    private Integer userId;
    private String username;
    @JsonIgnore
    private String passwordHash;
    private String role;
    private Boolean active;

    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
}
