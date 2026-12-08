package com.ecommerce.ecommerce_backend.user.mapper;

import com.ecommerce.ecommerce_backend.user.dto.UserRegistrationRequestDto;
import com.ecommerce.ecommerce_backend.user.dto.UserResponse;
import com.ecommerce.ecommerce_backend.user.dto.UserUpdateRequest;
import com.ecommerce.ecommerce_backend.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserRegistrationRequestDto userRegistrationRequestDto) {

        User user = new User();
        user.setName(userRegistrationRequestDto.getName());
        user.setEmail(userRegistrationRequestDto.getEmail());
        user.setPhone(userRegistrationRequestDto.getPhone());

        return user;
    }

    public User toUpdate( User user,
                          UserUpdateRequest request) {
        user.setName(request.getName());
        user.setPhone(request.getPhone());

        return user;
    }


    public UserResponse toResponse(User user) {
        UserResponse userResponse = new UserResponse();

        userResponse.setId(user.getId());
        userResponse.setName(user.getName());
        userResponse.setEmail(user.getEmail());
        userResponse.setPhone(user.getPhone());
        userResponse.setRole(user.getRole().toString());
        userResponse.setStatus(user.getStatus().toString());
        userResponse.setCreatedAt(user.getCreatedAt());

        return userResponse;
    }
}
