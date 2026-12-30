package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Post;

import java.util.List;

public interface PostRepo {
    List<Post> getPosts(int page, int size);

    Post getPostById(long postId);

    Post makePost(Post post);

    Post updatePost(Post post);

    Long deletePost(long userId, long postId);

}
