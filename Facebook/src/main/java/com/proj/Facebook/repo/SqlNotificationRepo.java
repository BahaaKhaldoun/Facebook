package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Notification;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class SqlNotificationRepo implements NotificationRepo {

    private final JdbcTemplate jdbcTemplate;

    public SqlNotificationRepo(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Notification> getNotifications(long id) {

        String sql = """
                SELECT id, recipient_id, actor_id, notification_type,
                       post_id, friend_request_id, is_read
                FROM notifications
                WHERE recipient_id = ?
                ORDER BY id DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            return new Notification(
                    rs.getLong("id"),
                    rs.getLong("recipient_id"),
                    rs.getLong("actor_id"),
                    Notification.Type.valueOf(rs.getString("notification_type")),
                    rs.getObject("post_id", Long.class),
                    rs.getObject("friend_request_id", Long.class),
                    rs.getBoolean("is_read"));
        }, id);
    }

    @Override
    public int read(long notificationId, long recipientId) {

        String sql = """
                UPDATE notifications
                SET
                is_read = TRUE
                WHERE id = ?
                AND recipient_id = ?
                """;

        return jdbcTemplate.update(sql, notificationId, recipientId);
    }

    @Override
    public void save(long recipientId, long actorId, Notification.Type type, Long postId, Long friendRequestId) {

        String sql= """
                INSERT INTO notifications(recipient_id,actor_id,notification_type,post_id,friend_request_id)
                VALUES(?,?,?,?,?)
                """;

        jdbcTemplate.update(sql,recipientId,actorId,type.name(),postId,friendRequestId);
    }
}
