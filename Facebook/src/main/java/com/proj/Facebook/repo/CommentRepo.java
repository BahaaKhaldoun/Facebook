package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Comment;

import java.util.List;

public interface CommentRepo {
    Comment commentPost(Comment comment);

    List<Comment> getComments();
}
