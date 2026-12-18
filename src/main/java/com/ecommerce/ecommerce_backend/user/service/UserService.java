package com.ecommerce.ecommerce_backend.user.service;

import com.ecommerce.ecommerce_backend.user.dto.UserRegistrationRequestDto;
import com.ecommerce.ecommerce_backend.user.dto.UserResponse;
import com.ecommerce.ecommerce_backend.user.dto.UserUpdateRequest;

public interface UserService {

    public UserResponse registerUser(UserRegistrationRequestDto userRegistrationRequestDto);

    public UserResponse updateUser(Long id, UserUpdateRequest updateRequest);

    public UserResponse getUserById(Long id);

    public UserResponse getUserByEmail(String email);
}
