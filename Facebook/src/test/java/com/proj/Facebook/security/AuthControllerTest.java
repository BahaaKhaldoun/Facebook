package com.proj.Facebook.security;

import com.proj.Facebook.security.controller.AuthController;
import com.proj.Facebook.security.jwt.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class)
class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private RegisterUseCase registerUseCase;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @Test
    void registerTest() throws Exception {

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "bahaa",
                                    "password": "bahaak1"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.message").value("done"));

        verify(registerUseCase).register(
                new LoginRequest("bahaa", "bahaak1")
        );
    }

    @Test
    void loginTest() throws Exception {
        LoginRequest request = new LoginRequest("bahaa", "bahaa");
        Authentication authentication = new UsernamePasswordAuthenticationToken(request.username(), request.password());
        when(authenticationManager.authenticate(any())).thenReturn(authentication);
        when(jwtService.generateToken("bahaa")).thenReturn("fakeToken");
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "username": "bahaa",
                                    "password": "bahaa"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(content().string("fakeToken"));

        verify(authenticationManager).authenticate(any());
        verify(jwtService).generateToken(request.username());
    }

    @Test
    void loginFailedTest() throws Exception {
        LoginRequest request = new LoginRequest("bahaa", "wrong password");
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad Credentials"));
        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                 "username":"bahaa",
                                 "password":"wrong password"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(content().string("user is not authenticated"));
        verify(authenticationManager).authenticate(any());
        verify(jwtService, never()).generateToken(request.username());
    }
}
