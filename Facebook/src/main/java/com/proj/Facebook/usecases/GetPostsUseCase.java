package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Post;
import com.proj.Facebook.repo.PostRepo;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GetPostsUseCase {
    private final PostRepo repo;

    public GetPostsUseCase(PostRepo repo) {
        this.repo = repo;
    }

    public List<Post> execute(int page, int size) {
        return repo.getPosts(page, size);
    }
}
