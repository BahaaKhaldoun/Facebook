package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Post;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.usecases.DeletePostUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DeletePostUseCaseTest {
    @Mock
    PostRepo repo;

    @InjectMocks
    DeletePostUseCase deletePostUseCase;

    @Test
    void deletePostUseCaseTest() {

        Post p = new Post(1, "hi", 1);

        when(repo.deletePost(p.getId(), p.getUserId()))
                .thenReturn(1);

        deletePostUseCase.execute(p.getUserId(), p.getId());

        verify(repo, times(1)).deletePost(p.getUserId(), p.getId());
    }
}
