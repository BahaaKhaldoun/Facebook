package com.proj.Facebook.usecases;

import com.proj.Facebook.controller.dto.PostDto;
import com.proj.Facebook.entity.Post;
import com.proj.Facebook.entity.Users;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.repo.UserRepo;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class UpdatePostUseCase {
    private final PostRepo postRepo;
    private final UserRepo userRepo;

    public UpdatePostUseCase(PostRepo postRepo,UserRepo userRepo) {
        this.postRepo = postRepo;
        this.userRepo=userRepo;
    }

    public PostDto execute(long postId , PostDto postDto, UserDetails currentUser) {

        Post post = postRepo.getPostById(postId);

        post.setContent(postDto.getContent());

        post.setImageUrl(postDto.getImageUrl());

        Users User = userRepo.getUserByUsername(currentUser.getUsername()).orElseThrow();

        if (post.getUserId()!=User.getId()) {
            throw new AccessDeniedException("You cannot update this post");
        }

        postRepo.updatePost(post);

        return new PostDto(post.getContent(),post.getUserId(),post.getImageUrl());

    }
}
