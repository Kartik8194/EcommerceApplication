package com.ecommerce.ecommerce_backend.user.service;

import com.ecommerce.ecommerce_backend.common.exception.BusinessException;
import com.ecommerce.ecommerce_backend.common.exception.ResourceNotFoundException;
import com.ecommerce.ecommerce_backend.user.dto.UserRegistrationRequestDto;
import com.ecommerce.ecommerce_backend.user.dto.UserResponse;
import com.ecommerce.ecommerce_backend.user.dto.UserUpdateRequest;
import com.ecommerce.ecommerce_backend.user.entity.User;
import com.ecommerce.ecommerce_backend.user.mapper.UserMapper;
import com.ecommerce.ecommerce_backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class UserServiceimpl implements UserService{

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserMapper userMapper;

    public UserServiceimpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userMapper = userMapper;
    }


    @Override
    @Transactional
    public UserResponse registerUser(UserRegistrationRequestDto userRegistrationRequestDto) {

        String normalizedEmail =
                userRegistrationRequestDto.getEmail().trim().toLowerCase();

        if(userRepository.existsByEmail(normalizedEmail)){
            throw new BusinessException("Email already exists");
        }

        User user = userMapper.toEntity(userRegistrationRequestDto);
        user.setEmail(normalizedEmail);
        String PasswordHash = passwordEncoder.encode(userRegistrationRequestDto.getPassword());
        user.setPasswordHash(PasswordHash);

        User savedUser = userRepository.save(user);

        return userMapper.toResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id){

        User user = userRepository.findById(id).orElseThrow
                (() -> new ResourceNotFoundException("User not found"));

        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {

        User user = userRepository.findById(id).orElseThrow
                (() -> new ResourceNotFoundException("User not found"));

        userMapper.toUpdate(user, request);

        User updatedUser = userRepository.save(user);

        return userMapper.toResponse(updatedUser);

    }

    @Override
    public UserResponse getUserByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with email: " + email
                        )
                );

        return userMapper.toResponse(user);

    }
}
