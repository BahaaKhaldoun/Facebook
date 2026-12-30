package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Post;
import com.proj.Facebook.exceptions.PostArgumentsException;
import com.proj.Facebook.exceptions.PostNotFoundException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SqlPostRepo implements PostRepo {

    private final JdbcTemplate jdbcTemplate;

    public SqlPostRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @Override
    public List<Post> getPosts(int page, int size) {

        int offset = page * size;

        String sql = """
                SELECT * FROM posts LIMIT ? OFFSET ?
                """;

        return jdbcTemplate.query(sql, (rs, RowNum) -> new Post(
                rs.getLong("id"), rs.getString("content"), rs.getLong("user_id"),rs.getString("image_url")), size, offset);
    }

    @Override
    public Post getPostById(long postId) {
        String sql = "SELECT id, content, user_id ,image_url FROM posts WHERE id = ?";
        return jdbcTemplate.queryForObject(sql,
                (rs, rowNum) -> new Post(
                        rs.getLong("id"), rs.getString("content"), rs.getLong("user_id"),rs.getString("image_url")),
                postId);
    }

    @Override
    public Post makePost(Post post) {

        try {
            String sql = """
                    INSERT INTO posts(content,user_id,image_url)
                    VALUES(?,?,?)
                    """;

            jdbcTemplate.update(sql, post.getContent(), post.getUserId(),post.getImageUrl());

            return post;

        } catch (IllegalArgumentException e) {
            throw new PostArgumentsException("there is an error in the arguments of the post that you are trying to update");
        }
    }

    @Override
    public Post updatePost(Post post) {

        try {
            String sql = """
                    UPDATE posts
                    SET
                    id=? ,content=?,user_id=?,image_url=?
                    WHERE id=?
                    """;

            long id = post.getId();

            jdbcTemplate.update(sql, id, post.getContent(), post.getUserId(),post.getImageUrl(), id);

            return post;

        } catch (NullPointerException e) {
            throw new PostNotFoundException("the post is not found in the system");
        } catch (IllegalArgumentException e) {
            throw new PostArgumentsException("there is an error in the arguments of the post that you are trying to update");
        }
    }

    @Override
    public Long deletePost(long userId, long postId) {
        try {
            String sql = """
                    DELETE FROM posts
                    WHERE id=? AND user_id=?
                    """;

            jdbcTemplate.update(sql, postId, userId);

            return postId;

        } catch (NullPointerException e) {
            throw new PostNotFoundException("the post is not found in the system");
        }
    }

}
