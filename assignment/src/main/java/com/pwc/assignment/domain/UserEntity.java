package com.pwc.assignment.domain;

import com.pwc.assignment.dto.UserDto;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20, unique = true)
    private String userId;

    @Column(nullable = false, length = 20)
    private String name;

    @Column(nullable = false, unique = true)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column
    private Role role;

    public UserEntity(UserDto userDto) {
        this.userId = userDto.getUserId();
        this.name = userDto.getName();
        this.password = userDto.getEncryptedPwd();
        this.role = userDto.getRole();
    }
}
