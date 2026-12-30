package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Post;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.usecases.GetPostsUseCase;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
public class GetPostUseCaseTest {
    @Mock
    private PostRepo repo;

    @InjectMocks
    private GetPostsUseCase getPostsUseCase;

    @Test
    void getPostUseCaseTest() {

        Post post = new Post(1L, "post", 2L);

        Mockito.when(repo.getPosts(1, 1)).thenReturn(List.of(post));

        List<Post> list = getPostsUseCase.execute(1, 1);

        Assertions.assertThat(list).containsExactly(post);
    }
}
