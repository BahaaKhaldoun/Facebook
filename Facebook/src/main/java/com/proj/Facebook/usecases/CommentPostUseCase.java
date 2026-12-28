package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Comment;
import com.proj.Facebook.repo.CommentRepo;
import org.springframework.stereotype.Component;

@Component
public class CommentPostUseCase {

    private final CommentRepo repo;

    public CommentPostUseCase(CommentRepo repo) {
        this.repo = repo;
    }

    public void execute(int postId, String content, int user_id) {
        // todo add validation   ?? i made it in the database
        Comment comment = new Comment(content, user_id, postId);
        repo.commentPost(comment);
    }
}
