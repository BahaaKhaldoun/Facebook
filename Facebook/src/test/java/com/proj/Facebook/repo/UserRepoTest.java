package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Users;
import com.proj.Facebook.controller.dto.UsersDto;
import com.proj.Facebook.security.LoginRequest;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestConstructor;

@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL) //what is this
@JdbcTest
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
@Import(SqlUserRepo.class)
public class UserRepoTest {
    private final UserRepo repo;

    public UserRepoTest(UserRepo repo) {
        this.repo = repo;
    }

    @Test
    void registerNewUserTest() {
        LoginRequest request = new LoginRequest("bahaa", "bahaak1");
        Users user = repo.register(request.username(), request.password()); //to get the new id for the user
        Users r = repo.getUserByUsername(request.username()).orElseThrow();
        Assertions.assertThat(r.getUsername()).isEqualTo(request.username());
        Assertions.assertThat(r.getPassword()).isEqualTo(request.password());
        Assertions.assertThat(r.getId()).isEqualTo(user.getId());
    }

    @Test
    void getUserByUsernameTest() {
        LoginRequest request = new LoginRequest("bahaa", "bahaak1");
        Users user = repo.register(request.username(), request.password());
        Users resultUser = repo.getUserByUsername("bahaa").orElseThrow();
        Assertions.assertThat(resultUser.getUsername()).isEqualTo(user.getUsername());
        Assertions.assertThat(resultUser.getPassword()).isEqualTo(user.getPassword());
        Assertions.assertThat(resultUser.getId()).isEqualTo(user.getId());
    }

    @Test
    void searchByUsernamePrioritizesExactThenPrefixThenShorterMatches() {
        repo.register("ali", "pw");
        repo.register("alice", "pw");
        repo.register("alicia", "pw");
        repo.register("bali", "pw");
        repo.register("malik", "pw");
        repo.register("bob", "pw");

        var results = repo.searchByUsername("ali");

        Assertions.assertThat(results)
                .extracting(UsersDto::username)
                .containsExactly("ali", "alice", "alicia", "bali", "malik");
    }
}
