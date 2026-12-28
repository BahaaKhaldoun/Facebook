package com.proj.Facebook.repo;

import com.proj.Facebook.controller.dto.UsersDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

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
    public UsersDto addFriend(long senderId, long receiverId) {
        String sql = """
                INSERT INTO
                friends(sender_id,receiver_id)
                VALUES(?,?)
                """;

        jdbcTemplate.update(sql, senderId, receiverId);

        return new UsersDto(senderId, userRepo.getUserById(senderId).getUsername());
    }

    @Override
    public UsersDto acceptFriendRequest(long receiverId, long senderId) {
        String sql = """
                UPDATE friends
                SET request_status = 'ACCEPTED'
                WHERE sender_id=? AND receiver_id=?
                AND request_status = 'PENDING'
                """;
        int updated = jdbcTemplate.update(sql, senderId, receiverId);
        if (updated == 0)
            throw new IllegalStateException("No pending friend request found");
        return new UsersDto(senderId, userRepo.getUserById(senderId).getUsername());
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
