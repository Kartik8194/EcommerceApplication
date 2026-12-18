package com.ecommerce.ecommerce_backend.user.controller;


import com.ecommerce.ecommerce_backend.common.response.ApiResponse;
import com.ecommerce.ecommerce_backend.user.dto.UserRegistrationRequestDto;
import com.ecommerce.ecommerce_backend.user.dto.UserResponse;
import com.ecommerce.ecommerce_backend.user.dto.UserUpdateRequest;
import com.ecommerce.ecommerce_backend.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping()
    public ResponseEntity<ApiResponse<UserResponse>> registerUser
            (@Valid @RequestBody UserRegistrationRequestDto request){

        UserResponse response = userService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).
                body(ApiResponse.success("User registered successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id){

        UserResponse response = userService.getUserById(id);

        return ResponseEntity.
                status(HttpStatus.OK).body(ApiResponse.success("User found successfully", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> updateUser
            (@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request){

        UserResponse response = userService.updateUser(id,request);

        return ResponseEntity.status(HttpStatus.OK).
                body(ApiResponse.success("User updated successfully", response));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails){

        UserResponse response = userService.getUserByEmail(userDetails.getUsername());

        return ResponseEntity.status(HttpStatus.OK).body(ApiResponse.success("User found successfully", response));
    }
}
