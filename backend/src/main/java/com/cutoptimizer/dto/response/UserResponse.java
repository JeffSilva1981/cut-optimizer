package com.cutoptimizer.dto.response;

import com.cutoptimizer.domain.account.Role;
import com.cutoptimizer.domain.account.User;

public record UserResponse(
        Long id,
        String name,
        String company,
        String email,
        Role role


) {
    public UserResponse(User user){
        this(
                user.getId(),
                user.getName(),
                user.getCompany(),
                user.getEmail(),
                user.getRole()
        );
    }
}
