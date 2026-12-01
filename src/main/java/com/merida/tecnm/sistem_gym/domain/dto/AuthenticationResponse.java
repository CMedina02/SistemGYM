package com.merida.tecnm.sistem_gym.domain.dto;

public class AuthenticationResponse {
    private final String accessToken;
    private final String tokenType = "Bearer";
    private final long expiresIn;

    public AuthenticationResponse(String accessToken, long expiresIn) {
        this.accessToken = accessToken;
        this.expiresIn = expiresIn;
    }

    public String getAccessToken() { return accessToken; }
    public String getTokenType() { return tokenType; }
    public long getExpiresIn() { return expiresIn; }
}
