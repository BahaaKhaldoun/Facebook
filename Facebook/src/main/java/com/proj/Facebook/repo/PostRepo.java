package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Post;

import java.util.List;

public interface PostRepo {
    List<Post> getPosts(int page, int size);

    void makePost(Post post);

    Post updatePost(Post post);

    int deletePost(int userId, int postId);

}
