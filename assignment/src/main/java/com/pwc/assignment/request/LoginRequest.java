package com.pwc.assignment.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

@Getter
public class LoginRequest {
    @NotNull
    private String userId;
    @NotNull
    private String password;
}
