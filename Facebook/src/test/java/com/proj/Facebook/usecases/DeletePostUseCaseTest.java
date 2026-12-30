package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Post;
import com.proj.Facebook.entity.Users;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.repo.UserRepo;
import com.proj.Facebook.usecases.DeletePostUseCase;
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
public class DeletePostUseCaseTest {
    @Mock
    PostRepo postRepo;

    @Mock
    UserRepo userRepo;

    @InjectMocks
    DeletePostUseCase deletePostUseCase;

    @Test
    void deletePostUseCaseTest() {
        Post post = new Post(7L, "hi", 1L);
        UserDetails currentUser = User.withUsername("owner").password("pw").roles("USER").build();
        when(userRepo.getUserByUsername("owner")).thenReturn(
                java.util.Optional.of(new Users(1L, "owner", "pw")));
        when(postRepo.getPostById(7L)).thenReturn(post);

        deletePostUseCase.execute(currentUser, 7L);

        verify(postRepo).deletePost(1L, 7L);
    }

    @Test
    void rejectsDeleteFromNonOwner() {
        Post post = new Post(7L, "hi", 1L);
        UserDetails currentUser = User.withUsername("other").password("pw").roles("USER").build();
        when(userRepo.getUserByUsername("other")).thenReturn(
                java.util.Optional.of(new Users(2L, "other", "pw")));
        when(postRepo.getPostById(7L)).thenReturn(post);

        assertThrows(AccessDeniedException.class,
                () -> deletePostUseCase.execute(currentUser, 7L));

        verify(postRepo, never()).deletePost(anyLong(), anyLong());
    }
}
