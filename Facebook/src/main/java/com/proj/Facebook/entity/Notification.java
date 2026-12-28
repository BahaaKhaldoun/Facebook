package com.proj.Facebook.entity;

public record Notification(
        long id,
        long recipientId,
        long actorId,
        Type type,
        Long postId,
        Long friendRequestId,
        boolean read
) {
    public enum Type {
        FRIEND_REQUEST,
        FRIEND_REQUEST_ACCEPTED,
        POST_LIKED,
        POST_COMMENTED
    }
}
