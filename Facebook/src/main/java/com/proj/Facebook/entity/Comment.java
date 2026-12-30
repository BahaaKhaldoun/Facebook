package com.proj.Facebook.entity;

public record Comment(
        String chat,
        long userId,
        long post_id
) {

}
