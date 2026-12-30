package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Comment;
import com.proj.Facebook.entity.Users;
import com.proj.Facebook.repo.CommentRepo;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.repo.UserRepo;
import com.proj.Facebook.usecases.CommentPostUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.proj.Facebook.entity.Post;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CommentPostUseCaseTest {
    @Mock
    CommentRepo repo;

    @Mock
    UserRepo userRepo;

    @Mock
    NotificationUseCase notificationUseCase;

    @Mock
    PostRepo postRepo;

    @InjectMocks
    CommentPostUseCase commentPostUseCase;

    @Test
    void commentPostUseCaseTest() {
        // given, when, then
        long postId = 5L;
        Comment comment = new Comment("hello", 1L, postId);
        UserDetails currentUser = User.withUsername("owner").password("pw").roles("USER").build();

        when(repo.commentPost(comment)).thenReturn(comment);
        when(userRepo.getUserByUsername("owner")).thenReturn(Optional.of(new Users(1L, "owner", "pw")));
        when(postRepo.getPostById(postId)).thenReturn(new Post(postId, "post", 9L));

        Comment result = commentPostUseCase.execute(postId, comment.chat(), currentUser);

        verify(repo).commentPost(comment);
        org.junit.jupiter.api.Assertions.assertEquals(comment, result);
        org.mockito.Mockito.verify(notificationUseCase).save(9L, 1L,
                com.proj.Facebook.entity.Notification.Type.POST_COMMENTED, postId, null);
    }
}
