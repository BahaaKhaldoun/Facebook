package com.proj.Facebook.usecases;

import com.proj.Facebook.controller.dto.PostDto;
import com.proj.Facebook.entity.Post;
import com.proj.Facebook.entity.Users;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.repo.UserRepo;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class CreatePostUseCase {
    private final PostRepo postRepo;
    private final UserRepo userRepo;

    public CreatePostUseCase(PostRepo postRepo,UserRepo userRepo) {
        this.postRepo=postRepo;
        this.userRepo=userRepo;
    }

    public PostDto execute(PostDto postDto , UserDetails currentUser) {

        Users user = userRepo.getUserByUsername(currentUser.getUsername()).orElseThrow();

        long user_id = user.getId();

        Post newPost = new Post(postDto.getContent(),user_id,postDto.getImageUrl());

        postRepo.makePost(newPost);

        return new PostDto(newPost.getContent(),newPost.getUserId(),newPost.getImageUrl());
    }
}
