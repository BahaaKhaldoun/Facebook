package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Notification;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepo {
    List<Notification> getNotifications(long id);

    int read(long notificationId, long recipientId);

    void save(long recipientId, long actorId, Notification.Type type,Long postId,Long friendRequestId);
}
