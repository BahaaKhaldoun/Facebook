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
        Post p = new Post(1L, "hi", 1L, "https://example.test/list-image.jpg");
        jdbcTemplate.update("INSERT INTO users(id,username,password) VALUES(?,?,?)", 1, "bahaa", "bahaa");
        jdbcTemplate.update("INSERT INTO posts(id,content,user_id,image_url) VALUES(?,?,?,?)", p.getId(), p.getContent(), p.getUserId(), p.getImageUrl());
        List<Post> list = repo.getPosts(0, 1);
        Assertions.assertThat(list).hasSize(1);
        Assertions.assertThat(list.getFirst().getId()).isEqualTo(p.getId());
        Assertions.assertThat(list.getFirst().getContent()).isEqualTo(p.getContent());
        Assertions.assertThat(list.getFirst().getImageUrl()).isEqualTo(p.getImageUrl());
    }

    @Test
    void getPostByIdTest() {
        jdbcTemplate.update("INSERT INTO users(id,username,password) VALUES(?,?,?)", 1, "bahaa", "bahaa");
        jdbcTemplate.update("INSERT INTO posts(id,content,user_id,image_url) VALUES(?,?,?,?)", 7, "hello", 1, "https://example.test/single-image.jpg");

        Post post = repo.getPostById(7L);

        Assertions.assertThat(post.getId()).isEqualTo(7L);
        Assertions.assertThat(post.getContent()).isEqualTo("hello");
        Assertions.assertThat(post.getUserId()).isEqualTo(1L);
        Assertions.assertThat(post.getImageUrl()).isEqualTo("https://example.test/single-image.jpg");
    }

    @Test
    void makePostTest() {
        Post p = new Post("hi", 1L, "https://example.test/create-image.jpg");
        jdbcTemplate.update("INSERT INTO users(id,username,password) VALUES(?,?,?)", 1, "bahaa", "bahaa");
        repo.makePost(p);
        List<Post> list = repo.getPosts(0, 1);
        Assertions.assertThat(list).hasSize(1);
        Assertions.assertThat(list.getFirst().getContent()).isEqualTo("hi");
        Assertions.assertThat(list.getFirst().getUserId()).isEqualTo(1L);
        Assertions.assertThat(list.getFirst().getImageUrl()).isEqualTo(p.getImageUrl());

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
        Post p = new Post(1L, "hi", 1L, "https://example.test/old-image.jpg");
        jdbcTemplate.update("INSERT INTO users(id,username,password) VALUES(?,?,?)", 1, "bahaa", "bahaa");
        jdbcTemplate.update("INSERT INTO posts(id,content,user_id,image_url) VALUES(?,?,?,?)", 1, "hi", 1, p.getImageUrl());
        Post updatedPost = new Post(1L, "hello", 1L, "https://example.test/updated-image.jpg");
        repo.updatePost(updatedPost);
        Assertions.assertThat(repo.getPosts(0, 1).getFirst().getContent()).isEqualTo(updatedPost.getContent());
        Assertions.assertThat(repo.getPostById(1L).getImageUrl()).isEqualTo(updatedPost.getImageUrl());
    }

}
