package com.cutoptimizer.factory;

import com.cutoptimizer.domain.account.Role;
import com.cutoptimizer.domain.account.User;

public final class UserFactory {

    public UserFactory(){

    }

    public static User createUser(String email, String passwordHash){

        User user = new User(
                "Ana",
                "Toyota",
                email,
                passwordHash,
                Role.USER
        );

        return user;
    }
}
