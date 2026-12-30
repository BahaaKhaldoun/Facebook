package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Post;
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
@Import(SqlPostRepo.class)
public class PostRepoTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private PostRepo repo;

    @Test
    void getPostsTest() {
        Post p = new Post(1L, "hi", 1L);
        jdbcTemplate.update("INSERT INTO users(id,username,password) VALUES(?,?,?)", 1, "bahaa", "bahaa");
        jdbcTemplate.update("INSERT INTO posts(id,content,user_id) VALUES(?,?,?)", p.getId(), p.getContent(), p.getUserId());
        List<Post> list = repo.getPosts(0, 1);
        Assertions.assertThat(list).hasSize(1);
        Assertions.assertThat(list.getFirst().getId()).isEqualTo(p.getId());
        Assertions.assertThat(list.getFirst().getContent()).isEqualTo(p.getContent());
    }

    @Test
    void getPostByIdTest() {
        jdbcTemplate.update("INSERT INTO users(id,username,password) VALUES(?,?,?)", 1, "bahaa", "bahaa");
        jdbcTemplate.update("INSERT INTO posts(id,content,user_id) VALUES(?,?,?)", 7, "hello", 1);

        Post post = repo.getPostById(7L);

        Assertions.assertThat(post.getId()).isEqualTo(7L);
        Assertions.assertThat(post.getContent()).isEqualTo("hello");
        Assertions.assertThat(post.getUserId()).isEqualTo(1L);
    }

    @Test
    void makePostTest() {
        Post p = new Post("hi", 1L);
        jdbcTemplate.update("INSERT INTO users(id,username,password) VALUES(?,?,?)", 1, "bahaa", "bahaa");
        repo.makePost(p);
        List<Post> list = repo.getPosts(0, 1);
        Assertions.assertThat(list).hasSize(1);
        Assertions.assertThat(list.getFirst().getContent()).isEqualTo("hi");
        Assertions.assertThat(list.getFirst().getUserId()).isEqualTo(1L);

    }

    @Test
    void deletePostTest() {
        Post p = new Post(2L, "delete me ", 2L);
        jdbcTemplate.update("INSERT INTO users(id,username,password) VALUES(?,?,?)", 2, "bahaa", "bahaa");
        jdbcTemplate.update("INSERT INTO posts(id,content,user_id) VALUES(?,?,?)", p.getId(), p.getContent(), p.getUserId());
        repo.deletePost(p.getUserId(), p.getId());
        Assertions.assertThat(repo.getPosts(0, 2)).isEmpty();
    }

    @Test
    void updatePost() {
        Post p = new Post(1L, "hi", 1L);
        jdbcTemplate.update("INSERT INTO users(id,username,password) VALUES(?,?,?)", 1, "bahaa", "bahaa");
        jdbcTemplate.update("INSERT INTO posts(id,content,user_id) VALUES(?,?,?)", 1, "hi", 1);
        Post updatedPost = new Post(1L, "hello", 1L);
        repo.updatePost(updatedPost);
        Assertions.assertThat(repo.getPosts(0, 1).getFirst().getContent()).isEqualTo(updatedPost.getContent());
    }

}
