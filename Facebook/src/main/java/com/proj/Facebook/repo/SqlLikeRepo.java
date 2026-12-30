package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Like;
import com.proj.Facebook.exceptions.PostLikedException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SqlLikeRepo implements LikeRepo {
    private final JdbcTemplate jdbcTemplate;

    public SqlLikeRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Like likePost(Like like) {

        try {
            String sql = """
                    INSERT INTO likes (user_id,posts_id)
                    VALUES(?,?)
                    """;

            jdbcTemplate.update(sql, like.userId(), like.postId());

            return like;
        } catch (DuplicateKeyException e) {
            throw new PostLikedException("the post is already liked");
        }
    }

    @Override
    public List<Like> getLikes() {

        String sql = """
                SELECT * FROM likes
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Like like = new Like(rs.getInt("user_id"), rs.getInt("posts_id"));

            return like;
        });
    }
}
