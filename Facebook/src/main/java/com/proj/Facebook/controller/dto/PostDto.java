package com.proj.Facebook.controller.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PostDto {
    String content;
    long userId;
    String imageUrl;

    public PostDto(String content, long userId) {
        this.content = content;
        this.userId = userId;
    }
}
