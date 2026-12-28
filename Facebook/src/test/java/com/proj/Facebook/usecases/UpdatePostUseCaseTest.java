package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Post;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.usecases.UpdatePostUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UpdatePostUseCaseTest {
    @Mock
    PostRepo repo;

    @InjectMocks
    UpdatePostUseCase updatePostUseCase;

    @Test
    void updatePostUseCaseTest() {
        Post p = new Post(1, "", 1);

        when(repo.updatePost(p)).thenReturn(p);

        updatePostUseCase.execute(p);

        verify(repo, times(1)).updatePost(p);
    }
}
