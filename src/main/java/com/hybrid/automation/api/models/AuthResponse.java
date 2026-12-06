package com.hybrid.automation.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * POJO representing Restful-Booker /auth response body.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthResponse {

    private String token;
    private String reason;

    public AuthResponse() {
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
