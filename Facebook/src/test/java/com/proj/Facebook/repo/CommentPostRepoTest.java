package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Comment;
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
@Import(SqlCommentRepo.class)
public class CommentPostRepoTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private CommentRepo repo;

    @Test
    void commentPostTest() {
        jdbcTemplate.update("INSERT INTO users(id,username,password) VALUES (?,?,?)", 2, "bahaa", "bahaa");
        jdbcTemplate.update("INSERT INTO posts(id,content,user_id) VALUES (?,?,?)", 3, "hi", 2);
        Comment comment = new Comment("comment", 2, 3);
        repo.commentPost(comment);
        Assertions.assertThat(repo.getComments()).containsExactly(comment);
    }

    @Test
    void getComments() {
        jdbcTemplate.update("INSERT INTO users(id,username,password) VALUES (?,?,?)", 7, "bahaa", "bahaa");
        jdbcTemplate.update("INSERT INTO posts(id,content,user_id) VALUES (?,?,?)", 3, "hi", 7);
        Comment comment = new Comment("comment", 7, 3);
        String sql = " INSERT INTO comments(content,user_id,posts_id) VALUES(?,?,?) ";
        jdbcTemplate.update(sql, comment.chat(), comment.userId(), comment.post_id());
        List<Comment> list = repo.getComments();
        Assertions.assertThat(list).containsExactly(comment);
    }

}
