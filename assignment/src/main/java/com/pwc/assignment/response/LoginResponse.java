package com.pwc.assignment.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.pwc.assignment.domain.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LoginResponse {
    private String userId;
    private String name;
    private Role role;
    private String token;
}
