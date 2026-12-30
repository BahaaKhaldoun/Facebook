package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Comment;
import com.proj.Facebook.exceptions.PostCommentedException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SqlCommentRepo implements CommentRepo {

    private final JdbcTemplate jdbcTemplate;

    public SqlCommentRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Comment> getComments() {

        String sql = """
                SELECT *
                FROM comments
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Comment comment =
                    new Comment(rs.getString("content"),
                            rs.getInt("user_id"),
                            rs.getInt("posts_id"));

            return comment;
        });
    }

    @Override
    public Comment commentPost(Comment comment) {

        try {

            String sql = """
                    INSERT INTO comments(content,user_id,posts_id)
                    VALUES(?,?,?)
                    """;

            jdbcTemplate.update(sql, comment.chat(), comment.userId(), comment.post_id());

            return comment;

        } catch (DuplicateKeyException e) {
            throw new PostCommentedException("the post is already commented");
        }
    }
}
