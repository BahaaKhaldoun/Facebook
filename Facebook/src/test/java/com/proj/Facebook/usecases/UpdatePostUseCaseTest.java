package com.proj.Facebook.usecases;

import com.proj.Facebook.controller.dto.PostDto;
import com.proj.Facebook.entity.Post;
import com.proj.Facebook.entity.Users;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.repo.UserRepo;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
public class UpdatePostUseCaseTest {
    @Mock
    PostRepo repo;

    @Mock
    UserRepo userRepo;

    @InjectMocks
    UpdatePostUseCase updatePostUseCase;

    @Test
    void updatePostUseCaseTest() {
        Post p = new Post(1L, "", 1L, "https://example.test/old-image.jpg");
        PostDto postDto = new PostDto("updated", 1, "https://example.test/new-image.jpg");
        UserDetails currentUser = User.withUsername("owner").password("pw").roles("USER").build();

        when(repo.getPostById(1L)).thenReturn(p);
        when(userRepo.getUserByUsername("owner")).thenReturn(java.util.Optional.of(new Users(1L, "owner", "pw")));
        when(repo.updatePost(p)).thenReturn(p);

        PostDto response = updatePostUseCase.execute(1L, postDto, currentUser);

        verify(repo, times(1)).getPostById(1L);
        verify(repo, times(1)).updatePost(p);
        org.junit.jupiter.api.Assertions.assertEquals("https://example.test/new-image.jpg", p.getImageUrl());
        org.junit.jupiter.api.Assertions.assertEquals("https://example.test/new-image.jpg", response.getImageUrl());
    }

    @Test
    void rejectsUpdateFromNonOwner() {
        Post p = new Post(1L, "original", 1L, "https://example.test/image.jpg");
        PostDto postDto = new PostDto("updated", 1);
        UserDetails currentUser = User.withUsername("other").password("pw").roles("USER").build();

        when(repo.getPostById(1L)).thenReturn(p);
        when(userRepo.getUserByUsername("other")).thenReturn(java.util.Optional.of(new Users(2L, "other", "pw")));

        assertThrows(AccessDeniedException.class,
                () -> updatePostUseCase.execute(1L, postDto, currentUser));

        verify(repo, never()).updatePost(any(Post.class));
    }
}
