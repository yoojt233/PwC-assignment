package com.pwc.assignment.service.impl;

import com.pwc.assignment.domain.UserEntity;
import com.pwc.assignment.dto.UserDto;
import com.pwc.assignment.repository.UserRepository;
import com.pwc.assignment.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.userRepository = userRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    @Override
    @Transactional
    public UserDto createUser(UserDto userDto) {
        userDto.setEncryptedPwd(bCryptPasswordEncoder.encode(userDto.getPassword()));
        UserEntity entity = new UserEntity(userDto);

        userRepository.save(entity);

        return userDto;
    }
}
