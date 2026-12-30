package com.proj.Facebook.entity;

import lombok.Getter;
import lombok.Setter;

@Getter
public class Post {
    long id;
    @Setter
    String content;
    long userId;

    public Post(String content, long userId) {
        this.content = content;
        this.userId = userId;
    }

    public Post(long id, String content, long userId) {
        this.id = id;
        this.content = content;
        this.userId = userId;
    }
}
