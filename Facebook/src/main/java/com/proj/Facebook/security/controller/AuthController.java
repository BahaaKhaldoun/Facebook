package com.proj.Facebook.security.controller;

import com.proj.Facebook.security.LoginRequest;
import com.proj.Facebook.security.RegisterResponse;
import com.proj.Facebook.security.RegisterUseCase;
import com.proj.Facebook.security.jwt.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final JwtService service;
    private final AuthenticationManager authenticationManager;
    private final RegisterUseCase registerUseCase;

    public AuthController(AuthenticationManager authenticationManager, RegisterUseCase registerUseCase, JwtService service) {
        this.authenticationManager = authenticationManager;
        this.registerUseCase = registerUseCase;
        this.service = service;

    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@RequestBody LoginRequest request) {

        registerUseCase.register(request);

        return new ResponseEntity<>(new RegisterResponse("done"), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<String> login(@RequestBody LoginRequest request) {

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    request.username()
                                    , request.password())
                    );

            String token = service.generateToken(authentication.getName());

            return new ResponseEntity<>(token, HttpStatus.OK);

        } catch (AuthenticationException e) {
            return new ResponseEntity<>("user is not authenticated", HttpStatus.UNAUTHORIZED);
        }
    }
}
