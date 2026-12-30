package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Users;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.repo.UserRepo;
import com.proj.Facebook.controller.dto.PostDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class CreatePostUseCaseTest {
    @Mock
    private PostRepo repo;

    @Mock
    private UserRepo userRepo;

    @InjectMocks
    private CreatePostUseCase createPostUseCase;

    @Test
    void createPostUseCaseTest() {

        UserDetails currentUser = User.withUsername("owner").password("pw").roles("USER").build();
        PostDto request = new PostDto("post", 999, "https://example.test/post-image.jpg");
        PostDto expectedResponse = new PostDto("post", 2, "https://example.test/post-image.jpg");

        Mockito.when(userRepo.getUserByUsername("owner"))
                .thenReturn(Optional.of(new Users(2L, "owner", "pw")));

        PostDto response = createPostUseCase.execute(request, currentUser);

        Mockito.verify(repo).makePost(Mockito.argThat(post ->
                post.getContent().equals("post")
                        && post.getUserId() == 2
                        && post.getImageUrl().equals("https://example.test/post-image.jpg")));
        org.junit.jupiter.api.Assertions.assertEquals(expectedResponse.getContent(), response.getContent());
        org.junit.jupiter.api.Assertions.assertEquals(expectedResponse.getUserId(), response.getUserId());
        org.junit.jupiter.api.Assertions.assertEquals(expectedResponse.getImageUrl(), response.getImageUrl());
    }

}
