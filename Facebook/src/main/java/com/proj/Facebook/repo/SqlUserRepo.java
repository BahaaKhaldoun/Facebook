package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Users;
import com.proj.Facebook.controller.dto.UsersDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class SqlUserRepo implements UserRepo {

    private final JdbcTemplate jdbcTemplate;
    public SqlUserRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Users> getUserByUsername(String username) {

        String sql = """
                SELECT *
                FROM users
                WHERE username=?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Users newUser = new Users(rs.getInt("id"), rs.getString("username"), rs.getString("password"));

            return newUser;

            }, username).stream().findFirst();
    }

    public Users register(String username, String password) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        String sql = """
                INSERT INTO users(username,password) VALUES(?,?)
                """;

        jdbcTemplate.update(con -> {

            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, username);

            ps.setString(2, password);

            return ps;

            }, keyHolder);

        return new Users((Long) keyHolder.getKeys().get("id"), username, password);
    }

    @Override
    public Users getUserById(long id) {

        String sql = """
                SELECT *
                FROM Users
                WHERE id=?
                """;

        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> {

            return new Users(rs.getInt("id"), rs.getString("username"), rs.getString("password"));

            }, id);
    }

    @Override
    public List<UsersDto> searchByUsername(String username) {

        String sql = """
                SELECT id, username
                FROM users
                WHERE username LIKE ?
                ORDER BY
                    CASE
                        WHEN username = ? THEN 0
                        WHEN username LIKE ? THEN 1
                        ELSE 2
                    END,
                    LENGTH(username),
                    username
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            return new UsersDto(rs.getInt("id"), rs.getString("username"));

            }, "%" + username + "%", username, username + "%");
    }
}
