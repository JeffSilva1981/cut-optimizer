package com.cutoptimizer.service;

import com.cutoptimizer.domain.account.Role;
import com.cutoptimizer.domain.account.User;
import com.cutoptimizer.dto.request.RegisterRequest;
import com.cutoptimizer.dto.response.UserResponse;
import com.cutoptimizer.repository.UserRepository;
import com.cutoptimizer.service.exceptions.EmailAlreadyInUseException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Locale;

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

        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getCompany(),
                savedUser.getEmail(),
                savedUser.getRole());
    }
}