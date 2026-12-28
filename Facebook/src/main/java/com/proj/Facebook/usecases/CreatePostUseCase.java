package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Post;
import com.proj.Facebook.repo.PostRepo;
import org.springframework.stereotype.Component;

@Component
public class CreatePostUseCase {
    private final PostRepo repo;

    public CreatePostUseCase(PostRepo repo) {
        this.repo = repo;
    }

    public void execute(Post post) {
        repo.makePost(post);
    }
}
