package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Post;
import com.proj.Facebook.repo.PostRepo;
import org.springframework.stereotype.Component;

@Component
public class UpdatePostUseCase {
    private final PostRepo repo;

    public UpdatePostUseCase(PostRepo repo) {
        this.repo = repo;
    }

    public boolean execute(Post post) {
        repo.updatePost(post);
        return true;
    }
}
