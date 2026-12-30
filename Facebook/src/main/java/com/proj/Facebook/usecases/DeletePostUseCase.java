package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Users;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.repo.UserRepo;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class DeletePostUseCase {
    private final PostRepo postRepo;
    private final UserRepo userRepo;

    public DeletePostUseCase(PostRepo postRepo,UserRepo userRepo) {
        this.postRepo = postRepo;
        this.userRepo=userRepo;
    }

    public void execute(UserDetails currentUser, long post_id) {

        Users User = userRepo.getUserByUsername(currentUser.getUsername()).orElseThrow();

        long user_id = User.getId();

        if (postRepo.getPostById(post_id).getUserId()!= user_id) {
            throw new AccessDeniedException("You cannot update this post");
        }

        postRepo.deletePost(user_id, post_id);

    }

}
