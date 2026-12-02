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
}
