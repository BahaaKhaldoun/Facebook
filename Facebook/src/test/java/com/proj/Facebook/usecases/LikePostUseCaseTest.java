package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Like;
import com.proj.Facebook.entity.Users;
import com.proj.Facebook.repo.LikeRepo;
import com.proj.Facebook.repo.PostRepo;
import com.proj.Facebook.repo.UserRepo;
import com.proj.Facebook.usecases.LikePostUseCase;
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
public class LikePostUseCaseTest {
    @Mock
    LikeRepo repo;

    @Mock
    UserRepo userRepo;

    @Mock
    NotificationUseCase notificationUseCase;

    @Mock
    PostRepo postRepo;

    @InjectMocks
    LikePostUseCase likePostUseCase;

    @Test
    void likePostUseCaseTest() {

        long postId = 5L;
        Like like = new Like(postId, 1L);
        UserDetails currentUser = User.withUsername("owner").password("pw").roles("USER").build();

        when(repo.likePost(like)).thenReturn(like);
        when(userRepo.getUserByUsername("owner")).thenReturn(Optional.of(new Users(1L, "owner", "pw")));
        when(postRepo.getPostById(postId)).thenReturn(new Post(postId, "post", 9L));

        Like result = likePostUseCase.execute(postId, currentUser);

        verify(repo).likePost(like);
        org.junit.jupiter.api.Assertions.assertEquals(like, result);
        org.mockito.Mockito.verify(notificationUseCase).save(9L, 1L,
                com.proj.Facebook.entity.Notification.Type.POST_LIKED, postId, null);
    }
}
