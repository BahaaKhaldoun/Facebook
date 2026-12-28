package com.proj.Facebook.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FriendRequest {
    private long id;
    private long senderId;
    private long receiverId;
    private Status status;

    public FriendRequest(long senderId, long receiverId) {
        this.id = 0L;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.status = Status.PENDING;

    }

    public enum Status {PENDING, ACCEPTED, REJECTED}
}
