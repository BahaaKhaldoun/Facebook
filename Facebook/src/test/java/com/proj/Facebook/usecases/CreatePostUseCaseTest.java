package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Post;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.usecases.CreatePostUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class CreatePostUseCaseTest {
    @Mock
    private PostRepo repo;

    @InjectMocks
    private CreatePostUseCase createPostUseCase;

    @Test
    void createPostUseCaseTest() {

        Post post = new Post(1, "post", 2);

        createPostUseCase.execute(post);

        Mockito.verify(repo).makePost(post);
    }

}
