package com.pwc.assignment.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;

@Getter
public class SignRequest {
    @NotNull
    @Size(min = 5, message = "Id cannot be less than five characters.")
    private String userId;
    @NotNull
    private String name;
    @NotNull
    @Size(min = 8, message = "Password must be equal or grater than 8 characters")
    private String password;
}
