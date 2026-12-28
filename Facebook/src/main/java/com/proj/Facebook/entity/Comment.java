package com.proj.Facebook.entity;

public record Comment(
        String chat,
        int userId,
        int post_id
) {

}
