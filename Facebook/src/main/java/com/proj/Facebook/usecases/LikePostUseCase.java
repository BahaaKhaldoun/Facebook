package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Like;
import com.proj.Facebook.repo.LikeRepo;
import org.springframework.stereotype.Component;

@Component
public class LikePostUseCase {
    private final LikeRepo repo;

    public LikePostUseCase(LikeRepo repo) {
        this.repo = repo;
    }

    public void execute(int postId, int user_id) {
        Like like = new Like(postId, user_id);
        repo.likePost(like);
    }
}
