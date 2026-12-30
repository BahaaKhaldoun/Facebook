package com.proj.Facebook.repo;

import com.proj.Facebook.controller.dto.UsersDto;
import org.junit.jupiter.api.Test;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestConstructor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@JdbcTest
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
@Import({SqlFriendsRepo.class, SqlUserRepo.class})
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class FriendsRepoTest {
    private final JdbcTemplate jdbcTemplate;
    private final FriendsRepo repo;

    FriendsRepoTest(JdbcTemplate jdbcTemplate, FriendsRepo repo) {
        this.jdbcTemplate = jdbcTemplate;
        this.repo = repo;
    }

    private void insertUser(long id, String username) {
        jdbcTemplate.update("INSERT INTO users(id, username, password) VALUES (?, ?, ?)", id, username, "pw");
    }

    @Test
    void getFriendsReturnsOnlyAcceptedOtherUsers() {
        insertUser(1, "alice");
        insertUser(2, "bob");
        insertUser(3, "cara");
        insertUser(4, "dave");
        jdbcTemplate.update("INSERT INTO friends(sender_id, receiver_id, request_status) VALUES (1, 2, 'ACCEPTED')");
        jdbcTemplate.update("INSERT INTO friends(sender_id, receiver_id, request_status) VALUES (3, 1, 'ACCEPTED')");
        jdbcTemplate.update("INSERT INTO friends(sender_id, receiver_id, request_status) VALUES (1, 4, 'PENDING')");

        assertThat(repo.getFriends(1)).containsExactlyInAnyOrder(
                new UsersDto(2, "bob"), new UsersDto(3, "cara"));
    }

    @Test
    void addFriendCreatesPendingRequestAndReturnsFriendRequestId() {
        insertUser(1, "alice");
        insertUser(2, "bob");

        long result = repo.addFriend(1, 2);

        assertThat(result).isEqualTo(jdbcTemplate.queryForObject(
                "SELECT id FROM friends WHERE sender_id = 1 AND receiver_id = 2", Long.class));
        assertThat(jdbcTemplate.queryForObject(
                "SELECT request_status FROM friends WHERE sender_id = 1 AND receiver_id = 2", String.class))
                .isEqualTo("PENDING");
    }

    @Test
    void acceptFriendRequestChangesPendingRequestToAccepted() {
        insertUser(1, "alice");
        insertUser(2, "bob");
        jdbcTemplate.update("INSERT INTO friends(sender_id, receiver_id, request_status) VALUES (1, 2, 'PENDING')");

        long result = repo.acceptFriendRequest(2, 1);

        assertThat(result).isEqualTo(jdbcTemplate.queryForObject(
                "SELECT id FROM friends WHERE sender_id = 1 AND receiver_id = 2", Long.class));
        assertThat(jdbcTemplate.queryForObject(
                "SELECT request_status FROM friends WHERE sender_id = 1 AND receiver_id = 2", String.class))
                .isEqualTo("ACCEPTED");
    }

    @Test
    void rejectFriendRequestChangesPendingRequestToRejected() {
        insertUser(1, "alice");
        insertUser(2, "bob");
        jdbcTemplate.update("INSERT INTO friends(sender_id, receiver_id, request_status) VALUES (1, 2, 'PENDING')");

        UsersDto result = repo.rejectFriendRequest(2, 1);

        assertThat(result).isEqualTo(new UsersDto(1, "alice"));
        assertThat(jdbcTemplate.queryForObject(
                "SELECT request_status FROM friends WHERE sender_id = 1 AND receiver_id = 2", String.class))
                .isEqualTo("REJECTED");
    }

    @Test
    void acceptFriendRequestThrowsWhenNoPendingRequestExists() {
        insertUser(1, "alice");
        insertUser(2, "bob");

        assertThatThrownBy(() -> repo.acceptFriendRequest(2, 1))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("No pending friend request found");
    }
}
