package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Like;
import com.proj.Facebook.entity.Notification;
import com.proj.Facebook.entity.Post;
import com.proj.Facebook.entity.Users;
import com.proj.Facebook.repo.LikeRepo;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.repo.UserRepo;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class LikePostUseCase {
    private final LikeRepo likeRepo;
    private final UserRepo userRepo;
    private final NotificationUseCase notificationUseCase;
    private final PostRepo postRepo;
    public LikePostUseCase(LikeRepo likeRepo,UserRepo userRepo,NotificationUseCase notificationUseCase,PostRepo postRepo) {
        this.likeRepo = likeRepo;
        this.userRepo=userRepo;
        this.notificationUseCase=notificationUseCase;
        this.postRepo=postRepo;
    }

    public Like execute(long postId, UserDetails currentUser) {

        Users user = userRepo.getUserByUsername(currentUser.getUsername()).orElseThrow();

        long user_id = user.getId();

        Like like = new Like(postId, user_id);

        Post likedPost = postRepo.getPostById(postId);

        notificationUseCase.save(likedPost.getUserId(),user_id, Notification.Type.POST_LIKED,postId,null);

        return likeRepo.likePost(like);
    }
}
