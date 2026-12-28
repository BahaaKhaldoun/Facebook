package com.proj.Facebook.security;

import com.proj.Facebook.entity.Users;
import com.proj.Facebook.repo.SqlUserRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RegisterUseCaseTest {
    @InjectMocks
    RegisterUseCase registerUseCase;
    @Mock
    private SqlUserRepo repo;
    @Mock
    private PasswordEncoder encoder;

    @Test
    void registerUseCaseTest() {

        LoginRequest request = new LoginRequest("bahaa", "bahaak1");
        String username = request.username();
        String password = request.password();
        String hashedPassword = "h#1#2";
        when(encoder.encode(password)).thenReturn(hashedPassword);
        when(repo.register(username, hashedPassword)).thenReturn(new Users(username, hashedPassword));
        registerUseCase.register(request);
        verify(encoder).encode(password);
        verify(repo).register(username, hashedPassword);

    }
}
