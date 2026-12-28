package com.proj.Facebook.usecases;

import com.proj.Facebook.repo.PostRepo;
import org.springframework.stereotype.Component;

@Component
public class DeletePostUseCase {
    private final PostRepo repo;

    public DeletePostUseCase(PostRepo repo) {
        this.repo = repo;
    }

    // todo: no list **
    public void execute(int user_id, int post_id) {
        repo.deletePost(user_id, post_id);

    }

}
