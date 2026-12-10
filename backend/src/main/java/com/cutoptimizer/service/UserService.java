package com.cutoptimizer.service;

import com.cutoptimizer.domain.account.Role;
import com.cutoptimizer.domain.account.User;
import com.cutoptimizer.dto.request.LoginRequest;
import com.cutoptimizer.dto.request.RegisterRequest;
import com.cutoptimizer.dto.response.UserResponse;
import com.cutoptimizer.repository.UserRepository;
import com.cutoptimizer.service.exceptions.EmailAlreadyInUseException;
import com.cutoptimizer.service.exceptions.UserNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse register (RegisterRequest request){

        String email = request.email().strip().toLowerCase(Locale.ROOT);

        if (userRepository.findByEmail(email).isPresent()){
            throw new EmailAlreadyInUseException("Já existe uma conta com este e-mail.");
        }

        var name = request.name();
        var company = request.company();
        var passwordHash = passwordEncoder.encode(request.password());
        var role = Role.USER;

        User newUser = new User(name, company, email, passwordHash, role);
        User savedUser = userRepository.save(newUser);

        return new UserResponse(savedUser);
    }

    public User validateCredentials(LoginRequest request){
        String email = request.email().strip().toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email).orElseThrow(
                ()-> new BadCredentialsException("E-mail ou senha inválidos."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())){
            throw new BadCredentialsException("E-mail ou senha inválidos.");
        }

        return user;
    }

    public Optional<UserResponse> findById(Long id){
        return userRepository.findById(id)
                .map(UserResponse::new);
    }

    public Page<UserResponse> findAll(Pageable pageable){
        return userRepository.findAll(pageable)
                .map(UserResponse::new);
    }

    @Transactional
    public void deleteAccountById(Long id){

        int deleteAccount = userRepository.deleteAccountById(id);

        if (deleteAccount == 0){
            throw new UserNotFoundException(id);
        }
    }
}