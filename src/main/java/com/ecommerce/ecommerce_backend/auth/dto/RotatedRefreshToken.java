package com.ecommerce.ecommerce_backend.auth.dto;

import com.ecommerce.ecommerce_backend.user.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RotatedRefreshToken {

    private User user;
    private String rawRefreshToken;
}
