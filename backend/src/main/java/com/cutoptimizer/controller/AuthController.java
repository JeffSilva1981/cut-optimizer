package com.cutoptimizer.controller;

import com.cutoptimizer.domain.account.User;
import com.cutoptimizer.dto.request.LoginRequest;
import com.cutoptimizer.dto.request.RegisterRequest;
import com.cutoptimizer.dto.response.LoginResponse;
import com.cutoptimizer.dto.response.UserResponse;
import com.cutoptimizer.service.JwtService;
import com.cutoptimizer.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService service;
    private final JwtService jwtService;

    public AuthController(UserService service, JwtService jwtService) {
        this.service = service;
        this.jwtService = jwtService;
    }


    @PostMapping("/register")
    public ResponseEntity<UserResponse> register (@Valid @RequestBody RegisterRequest request){
       UserResponse userResponse = service.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request){
        User user = service.validateCredentials(request);
        String accessToken = jwtService.generateToken(user);
        return new LoginResponse(accessToken);
    }
}
