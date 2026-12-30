package com.proj.Facebook.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@AllArgsConstructor
public class Post {
    long id;
    @Setter
    String content;
    long userId;
    @Setter
    String imageUrl;


    public Post(String content, long userId) {
        this.content = content;
        this.userId = userId;
    }

    public Post(long id, String content, long userId) {
        this.id = id;
        this.content = content;
        this.userId = userId;
    }

    public Post(String content, long userId, String imageUrl) {
        this.content = content;
        this.userId = userId;
        this.imageUrl = imageUrl;
    }
}
