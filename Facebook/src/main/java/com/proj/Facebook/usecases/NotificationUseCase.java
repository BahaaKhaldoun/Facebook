package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Notification;
import com.proj.Facebook.entity.Users;
import com.proj.Facebook.exceptions.NotificationNotFoundException;
import com.proj.Facebook.repo.NotificationRepo;
import com.proj.Facebook.repo.UserRepo;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationUseCase {
    private final NotificationRepo notificationRepo;
    private final UserRepo userRepo;
    public NotificationUseCase(NotificationRepo notificationRepo, UserRepo userRepo) {
        this.notificationRepo = notificationRepo;
        this.userRepo = userRepo;
    }

    public List<Notification> getNotifications(String username) {

        Users users = userRepo.getUserByUsername(username).orElseThrow();

        return notificationRepo.getNotifications(users.getId());
    }

    public void read(long notificationId, String username) {

        Users users = userRepo.getUserByUsername(username).orElseThrow();

        int updated = notificationRepo.read(notificationId, users.getId());

        if (updated != 1)
            throw new NotificationNotFoundException("notification does not exists");
    }

    public void save(long recipientId, long actorId, Notification.Type type,Long postId,Long friendRequestId) {

        notificationRepo.save(recipientId,actorId,type,postId,friendRequestId);
    }
}
