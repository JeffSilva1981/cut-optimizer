package com.cutoptimizer.controller;

import com.cutoptimizer.dto.request.RegisterRequest;
import com.cutoptimizer.dto.response.UserResponse;
import com.cutoptimizer.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService service;

    public AuthController(UserService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register (@Valid @RequestBody RegisterRequest request){
       UserResponse userResponse = service.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
    }
}
