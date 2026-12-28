package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Like;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LikeRepo {
    Like likePost(Like like);

    List<Like> getLikes();
}
