package com.pwc.assignment.controller;

import com.pwc.assignment.domain.Role;
import com.pwc.assignment.dto.UserDto;
import com.pwc.assignment.request.LoginRequest;
import com.pwc.assignment.request.SignRequest;
import com.pwc.assignment.response.LoginResponse;
import com.pwc.assignment.response.SignResponse;
import com.pwc.assignment.global.security.CustomUserDetails;
import com.pwc.assignment.global.security.JwtTokenProvider;
import com.pwc.assignment.service.UserService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final ModelMapper modelMapper;

    @Autowired
    public UserController(
            UserService userService,
            AuthenticationManager authenticationManager,
            JwtTokenProvider jwtTokenProvider,
            ModelMapper modelMapper
    ) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.modelMapper = modelMapper;
    }

    @PostMapping
    public ResponseEntity<SignResponse> createUser(@Valid @RequestBody SignRequest signRequest) {
        UserDto userDto = modelMapper.map(signRequest, UserDto.class);
        if (userDto.getRole() == null) userDto.setRole(Role.USER);

        UserDto temp = userService.createUser(userDto);
        SignResponse res = modelMapper.map(temp, SignResponse.class);

        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUserId(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        String token = jwtTokenProvider.generateToken(authentication);
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        LoginResponse res = new LoginResponse(loginRequest.getUserId(), user.getName(), user.getRole(), token);

        return ResponseEntity.status(HttpStatus.OK).body(res);
    }
}
