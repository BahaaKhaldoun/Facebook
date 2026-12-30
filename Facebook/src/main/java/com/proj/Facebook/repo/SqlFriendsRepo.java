package com.proj.Facebook.repo;

import com.proj.Facebook.controller.dto.UsersDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.sql.PreparedStatement;
import java.sql.Statement;

@Repository
public class SqlFriendsRepo implements FriendsRepo {
    private final JdbcTemplate jdbcTemplate;
    private final UserRepo userRepo;

    public SqlFriendsRepo(JdbcTemplate jdbcTemplate, UserRepo repo) {
        this.jdbcTemplate = jdbcTemplate;
        this.userRepo = repo;
    }

    @Override
    public List<UsersDto> getFriends(long senderId) {

        String sql = """
                SELECT u.id,u.username
                FROM friends f
                JOIN users u ON u.id=
                CASE
                 WHEN f.sender_id=? THEN f.receiver_id
                 ELSE f.sender_id
                END
                WHERE (f.sender_id=? OR f.receiver_id=?)
                AND f.request_status='ACCEPTED'
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            return new UsersDto(rs.getInt("id"), rs.getString("username"));
        }, senderId, senderId, senderId);
    }

    @Override
    public long addFriend(long senderId, long receiverId) {

        String sql = """
                INSERT INTO
                friends(sender_id,receiver_id)
                VALUES(?,?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            statement.setLong(1, senderId);

            statement.setLong(2, receiverId);

            return statement;

            }, keyHolder);

        return keyHolder.getKey().longValue();
    }

    @Override
    public long acceptFriendRequest(long receiverId, long senderId) {

        String findSql = "SELECT id FROM friends WHERE sender_id=? AND receiver_id=? AND request_status='PENDING'";

        List<Long> requestIds = jdbcTemplate.query(findSql, (rs, rowNum) -> rs.getLong("id"), senderId, receiverId);

        if (requestIds.isEmpty())
            throw new IllegalStateException("No pending friend request found");

        String updateSql = """
                UPDATE friends
                SET request_status = 'ACCEPTED'
                WHERE id=?
                AND request_status = 'PENDING'
                """;

        int updated = jdbcTemplate.update(updateSql, requestIds.getFirst());

        if (updated == 0)
            throw new IllegalStateException("No pending friend request found");

        return requestIds.getFirst();
    }

    @Override
    public UsersDto rejectFriendRequest(long receiverId, long senderId) {

        String sql = """
                UPDATE friends
                SET request_status = 'REJECTED'
                WHERE sender_id=? AND receiver_id=?
                AND request_status = 'PENDING'
                """;

        int updated = jdbcTemplate.update(sql, senderId, receiverId);

        if (updated == 0)
            throw new IllegalStateException("No pending friend request found");

        return new UsersDto(senderId, userRepo.getUserById(senderId).getUsername());

    }
}
