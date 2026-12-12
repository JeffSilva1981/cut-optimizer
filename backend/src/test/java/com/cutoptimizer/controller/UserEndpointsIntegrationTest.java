package com.cutoptimizer.controller;

import com.cutoptimizer.config.SecurityConfig;
import com.cutoptimizer.domain.account.Role;
import com.cutoptimizer.dto.response.UserResponse;
import com.cutoptimizer.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AdminController.class, UserController.class})
@Import({SecurityConfig.class, UserEndpointsIntegrationTest.SecurityTestConfiguration.class})
class UserEndpointsIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void listUsersReturnsUnauthorizedWhenTokenIsMissing() throws Exception {
        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void listUsersReturnsForbiddenWhenUserIsNotAdmin() throws Exception {

        String token = "token-de-teste";

        Jwt jwt = Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .subject("1")
                .claim("role", "USER")
                .build();

        when(jwtDecoder.decode(token)).thenReturn(jwt);

        mockMvc.perform(get("/api/admin/users")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void listUsersReturnsOkWhenUserIsAdmin() throws Exception {
        String token = "token-de-teste";

        Jwt jwt = Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .subject("1")
                .claim("role", "ADMIN")
                .build();

        UserResponse user = new UserResponse(
                2L, "Ana", "Empresa Teste", "ana@example.com", Role.USER
        );

        when(userService.findAll(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(user)));

        when(jwtDecoder.decode(token)).thenReturn(jwt);

        mockMvc.perform(get("/api/admin/users")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").
                        value("ana@example.com"));

    }

    @Test
    void meReturnsAuthenticatedUserProfile() throws Exception {
        String userEmail = "contato@gmail.com";
        String token = "token-de-teste";
        Long id = 1L;

        UserResponse userReturn = new UserResponse(id,"Ana", "Toyota", userEmail, Role.USER);

        Jwt jwt = Jwt.withTokenValue(token)
                .header("alg", "HS256")
                .subject(id.toString())
                .claim("role", "USER")
                .build();

        when(userService.findById(id)).thenReturn(Optional.of(userReturn));
        when(jwtDecoder.decode(token)).thenReturn(jwt);

        mockMvc.perform(get("/api/users/me")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"))
                .andExpect(jsonPath("$.email").value(userEmail));

    }

    @TestConfiguration
    @EnableWebSecurity
    @EnableSpringDataWebSupport
    static class SecurityTestConfiguration {
    }
}