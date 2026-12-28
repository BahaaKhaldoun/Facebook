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

    // todo use pagination **
    @Override
    public List<Post> getPosts(int page, int size) {
        int offset = page * size;
        String sql = """
                SELECT * FROM posts LIMIT ? OFFSET ?
                """;
        return jdbcTemplate.query(sql, (rs, RowNum) ->
                new Post(rs.getInt("id"), rs.getString("content"), rs.getInt("user_id")), size, offset
        );
    }

    @Override
    public void makePost(Post post) {
        try {
            String sql = """
                    INSERT INTO posts(content,user_id)
                    VALUES(?,?)
                    """;
            jdbcTemplate.update(sql, post.getContent(), post.getUserId());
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
                    id=? ,content=?,user_id=?
                    WHERE id=?
                    """;
            int id = post.getId();
            jdbcTemplate.update(sql, id, post.getContent(), post.getUserId(), id);
            return post;
        } catch (NullPointerException e) {
            throw new PostNotFoundException("the post is not found in the system");
        } catch (IllegalArgumentException e) {
            throw new PostArgumentsException("there is an error in the arguments of the post that you are trying to update");
        }
    }

    @Override
    public int deletePost(int userId, int postId) {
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
    // todo: catch generic jdbc exception and throw custom one **


}
