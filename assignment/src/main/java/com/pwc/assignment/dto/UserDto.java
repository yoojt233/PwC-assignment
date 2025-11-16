package com.pwc.assignment.dto;

import com.pwc.assignment.domain.Role;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class UserDto {
    private String userId;
    private String name;
    private String password;
    private String encryptedPwd;
    private Date createdAt;
    private Role role;
}
