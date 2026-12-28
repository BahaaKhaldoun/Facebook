package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Like;
import com.proj.Facebook.repo.LikeRepo;
import com.proj.Facebook.usecases.LikePostUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LikePostUseCaseTest {
    @Mock
    LikeRepo repo;

    @InjectMocks
    LikePostUseCase likePostUseCase;

    @Test
    void likePostUseCaseTest() {

        Like like = new Like(1, 1);

        when(repo.likePost(like)).thenReturn(like);

        likePostUseCase.execute(like.postId(), like.userId());

        verify(repo).likePost(like);
    }
}
