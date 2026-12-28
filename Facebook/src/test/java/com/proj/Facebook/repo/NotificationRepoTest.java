package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Notification;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.EmbeddedDatabaseConnection;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
@AutoConfigureTestDatabase(connection = EmbeddedDatabaseConnection.H2)
@Import(SqlNotificationRepo.class)
class NotificationRepoTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private NotificationRepo notificationRepo;

    private void insertUsersAndPost() {
        jdbcTemplate.update("INSERT INTO users(id, username, password) VALUES (1, 'alice', 'pw')");
        jdbcTemplate.update("INSERT INTO users(id, username, password) VALUES (2, 'bob', 'pw')");
        jdbcTemplate.update("INSERT INTO posts(id, content, user_id) VALUES (10, 'A post', 2)");
    }

    @Test
    void savesAndGetsNotificationForRecipient() {
        insertUsersAndPost();

        notificationRepo.save(2L, 1L, Notification.Type.POST_LIKED, 10L, null);

        List<Notification> notifications = notificationRepo.getNotifications(2L);
        assertThat(notifications).hasSize(1);
        Notification notification = notifications.getFirst();
        assertThat(notification.recipientId()).isEqualTo(2L);
        assertThat(notification.actorId()).isEqualTo(1L);
        assertThat(notification.type()).isEqualTo(Notification.Type.POST_LIKED);
        assertThat(notification.postId()).isEqualTo(10L);
        assertThat(notification.friendRequestId()).isNull();
        assertThat(notification.read()).isFalse();
        assertThat(notificationRepo.getNotifications(1L)).isEmpty();
    }

    @Test
    void marksNotificationReadOnlyForItsRecipient() {
        insertUsersAndPost();
        notificationRepo.save(2L, 1L, Notification.Type.POST_LIKED, 10L, null);
        long notificationId = jdbcTemplate.queryForObject(
                "SELECT id FROM notifications WHERE recipient_id = 2", Long.class);

        assertThat(notificationRepo.read(notificationId, 1L)).isZero();
        assertThat(notificationRepo.read(notificationId, 2L)).isEqualTo(1);
        assertThat(notificationRepo.getNotifications(2L).getFirst().read()).isTrue();
    }
}
