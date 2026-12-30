package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Comment;
import com.proj.Facebook.entity.Notification;
import com.proj.Facebook.entity.Post;
import com.proj.Facebook.entity.Users;
import com.proj.Facebook.repo.CommentRepo;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.repo.UserRepo;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class CommentPostUseCase {

    private final CommentRepo commentRepo;
    private final UserRepo userRepo;
    private final NotificationUseCase notificationUseCase;
    private final PostRepo postRepo;

    public CommentPostUseCase(CommentRepo commentRepo, UserRepo userRepo, NotificationUseCase notificationUseCase, PostRepo postRepo) {
        this.commentRepo = commentRepo;
        this.userRepo = userRepo;
        this.notificationUseCase = notificationUseCase;
        this.postRepo = postRepo;
    }

    public Comment execute(long postId, String content, UserDetails currentUser) {

        Users user = userRepo.getUserByUsername(currentUser.getUsername()).orElseThrow();

        long user_id = user.getId();

        Comment comment = new Comment(content, user_id, postId);

        Post commentedPost = postRepo.getPostById(postId);

        notificationUseCase.save(commentedPost.getUserId(),user_id, Notification.Type.POST_COMMENTED,postId,null);

        return commentRepo.commentPost(comment);
    }
}
