package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Notification;
import com.proj.Facebook.entity.Users;
import com.proj.Facebook.exceptions.NotificationNotFoundException;
import com.proj.Facebook.repo.NotificationRepo;
import com.proj.Facebook.repo.UserRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationUseCaseTest {
    @Mock
    private NotificationRepo notificationRepo;
    @Mock
    private UserRepo userRepo;

    private NotificationUseCase notificationUseCase;

    @BeforeEach
    void setUp() {
        notificationUseCase = new NotificationUseCase(notificationRepo, userRepo);
    }

    @Test
    void savePassesNotificationDetailsToRepository() {
        notificationUseCase.save(2L, 1L, Notification.Type.POST_LIKED, 10L, null);

        verify(notificationRepo).save(2L, 1L, Notification.Type.POST_LIKED, 10L, null);
    }

    @Test
    void readResolvesRecipientAndMarksTheirNotificationRead() {
        when(userRepo.getUserByUsername("bob"))
                .thenReturn(Optional.of(new Users(2L, "bob", "pw")));
        when(notificationRepo.read(5L, 2L)).thenReturn(1);

        notificationUseCase.read(5L, "bob");

        verify(notificationRepo).read(5L, 2L);
    }

    @Test
    void readThrowsWhenNotificationDoesNotBelongToRecipientOrDoesNotExist() {
        when(userRepo.getUserByUsername("bob"))
                .thenReturn(Optional.of(new Users(2L, "bob", "pw")));
        when(notificationRepo.read(5L, 2L)).thenReturn(0);

        assertThatThrownBy(() -> notificationUseCase.read(5L, "bob"))
                .isInstanceOf(NotificationNotFoundException.class);
    }
}
