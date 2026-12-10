package com.cutoptimizer.controller;

import com.cutoptimizer.dto.response.UserResponse;
import com.cutoptimizer.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService service;

    public AdminController(UserService service) {
        this.service = service;
    }

    @GetMapping("/ping")
    public String ping(){
        return "Acesso administrativo liberado.";
    }

    @GetMapping("/users")
    public ResponseEntity<Page<UserResponse>> listUsers(
            @PageableDefault(size = 20, sort = "id") Pageable pageable){
        Page<UserResponse> result = service.findAll(pageable);
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id){
        service.deleteAccountById(id);
        return ResponseEntity.noContent().build();
    }
}
