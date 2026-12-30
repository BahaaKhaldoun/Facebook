package com.proj.Facebook.security;

import com.proj.Facebook.entity.Users;
import com.proj.Facebook.exceptions.UserNameAlreadyExistsException;
import com.proj.Facebook.repo.SqlUserRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class RegisterUseCase {

    private final SqlUserRepo repo;
    private final PasswordEncoder encoder;
    public RegisterUseCase(SqlUserRepo repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public Users register(LoginRequest request) {

        if (repo.getUserByUsername(request.username()).isPresent())
            throw new UserNameAlreadyExistsException();

        return repo.register(request.username(), encoder.encode(request.password()));
    }
}
