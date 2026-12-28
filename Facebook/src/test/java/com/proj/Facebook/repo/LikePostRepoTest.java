package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Like;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

@JdbcTest
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
@Import(SqlLikeRepo.class)
public class LikePostRepoTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private LikeRepo repo;

    @Test
    void getLikesTest() {
        jdbcTemplate.update("INSERT INTO users(id,username,password) VALUES(?,?,?)", 5, "bahaa", "bahaa");
        jdbcTemplate.update("INSERT INTO posts(id,content,user_id) VALUES(?,?,?)", 10, "hi", 5);
        Like like = new Like(5, 10);
        String sql = "INSERT INTO likes (id,user_id,posts_id) VALUES(?,?,?) ";
        jdbcTemplate.update(sql, 1, like.userId(), like.postId());
        List<Like> list = repo.getLikes();
        Assertions.assertThat(list).contains(like);
    }

    @Test
    public void likePostTest() {
        jdbcTemplate.update("INSERT INTO users(id,username,password) VALUES(?,?,?)", 1, "bahaa", "bahaa");
        jdbcTemplate.update("INSERT INTO posts(content,user_id) VALUES(?,?)", "hi", 1);
        Like like = new Like(1, 1);
        repo.likePost(like);
        String sql = "SELECT * FROM likes";
        List<Like> list =
                jdbcTemplate.query(sql, (rs, rowNum) -> {
                    return new Like(rs.getInt("user_id"),
                            rs.getInt("posts_id"));
                });
        Assertions.assertThat(list).containsExactly(like);
    }
}
