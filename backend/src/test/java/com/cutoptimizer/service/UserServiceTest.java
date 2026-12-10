package com.cutoptimizer.service;

import com.cutoptimizer.domain.account.Role;
import com.cutoptimizer.domain.account.User;
import com.cutoptimizer.dto.request.LoginRequest;
import com.cutoptimizer.dto.request.RegisterRequest;
import com.cutoptimizer.dto.response.UserResponse;
import com.cutoptimizer.factory.UserFactory;
import com.cutoptimizer.repository.UserRepository;
import com.cutoptimizer.service.exceptions.EmailAlreadyInUseException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import static org.assertj.core.api.Assertions.assertThat;
import com.cutoptimizer.service.exceptions.UserNotFoundException;
import static org.assertj.core.api.Assertions.assertThatThrownBy;


import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository repository;

    @Mock
    private PasswordEncoder passwordEncoder;
    private UserService service;

    @BeforeEach
    void setUp(){

        service = new UserService(repository, passwordEncoder);
    }

    @Test
    void findAllMapsUsersAndPreservesPagination(){

        //Arrange
        PageRequest pageable = PageRequest.of(0, 1);

        User user = UserFactory.createUser("contato@gmail.com", "password");

        Page<User> userPage = new PageImpl<>(List.of(user), pageable, 3);

        when(repository.findAll(pageable)).thenReturn(userPage);

        //Act
        Page<UserResponse> result = service.findAll(pageable);

        //Assert
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).email()).isEqualTo(user.getEmail());
        assertThat(result.getTotalElements()).isEqualTo(3);
        assertThat(result.getTotalPages()).isEqualTo(3);
    }

    @Test
    void deleteAccountByIdThrowsWhenUserDoesNotExist(){
        Long id = 99L;

        when(repository.deleteAccountById(id)).thenReturn(0);

        assertThatThrownBy(() -> service.deleteAccountById(id))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void registerThrowsWhenEmailIsAlreadyInUse(){
        String email = "contato@gmail.com";

        RegisterRequest registerRequest = new RegisterRequest(
                "Jeferson", "JKcards", email, "password"
        );

        User user = UserFactory.createUser(email, "password-hash");

        when(repository.findByEmail(email)).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> service.register(registerRequest))
                .isInstanceOf(EmailAlreadyInUseException.class);
    }

    @Test
    void validateCredentialsThrowsWhenPasswordIsIncorrect(){

        String email = "contato@gmail.com";
        String incorrectPassword = "incorrect-password";
        String storeHash = "hash-test";

        LoginRequest loginRequest = new LoginRequest(email, incorrectPassword);

        User existingUser = UserFactory.createUser(email, storeHash);

        when(repository.findByEmail(email)).thenReturn(Optional.of(existingUser));
        when(passwordEncoder.matches(incorrectPassword, storeHash)).thenReturn(false);

        assertThatThrownBy(() -> service.validateCredentials(loginRequest))
                .isInstanceOf(BadCredentialsException.class);

    }
}
