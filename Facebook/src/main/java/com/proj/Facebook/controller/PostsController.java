package com.proj.Facebook.controller;

import com.proj.Facebook.controller.dto.PostDto;
import com.proj.Facebook.entity.Post;
import com.proj.Facebook.usecases.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/posts")
public class PostsController {
    private final GetPostsUseCase getPostsUseCase;
    private final CreatePostUseCase createPostUseCase;
    private final UpdatePostUseCase updatePostUseCase;
    private final DeletePostUseCase deletePostUseCase;
    private final LikePostUseCase likePostUseCase;
    private final CommentPostUseCase commentPostUseCase;
    public PostsController(GetPostsUseCase getPostsUseCase, CreatePostUseCase createPostUseCase, UpdatePostUseCase updatePostUseCase, DeletePostUseCase deletePostUseCase, LikePostUseCase likePostUseCase, CommentPostUseCase commentPostUseCase) {
        this.getPostsUseCase = getPostsUseCase;
        this.createPostUseCase = createPostUseCase;
        this.updatePostUseCase = updatePostUseCase;
        this.deletePostUseCase = deletePostUseCase;
        this.likePostUseCase = likePostUseCase;
        this.commentPostUseCase = commentPostUseCase;
    }
    @GetMapping("")
    public ResponseEntity<List<PostDto>> getPosts(@RequestParam int page, @RequestParam int size) {
        List<PostDto> list = new ArrayList<>();
        for (Post p : getPostsUseCase.execute(page, size))
            list.add(new PostDto(p.getContent(), p.getUserId()));
        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    @PostMapping("/{user_id}")
    public ResponseEntity<String> createPost(@RequestBody Post post, @PathVariable int user_id) {
        try {
            createPostUseCase.execute(post);
            return new ResponseEntity<>("post is done", HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>("there is an error in creating post", HttpStatus.BAD_REQUEST);
         }
        }


    // todo: use exceptions instead of returning booleans
    @PutMapping("/{user_id}")
    public ResponseEntity<String> updatePost(@RequestBody Post post, @PathVariable int user_id) {
        updatePostUseCase.execute(post);
        return new ResponseEntity<>("post updated", HttpStatus.OK);
    }

    @DeleteMapping("/{user_id}/{post_id}")
    public ResponseEntity<String> deletePost(@PathVariable int user_id, @PathVariable int post_id) {
        deletePostUseCase.execute(user_id, post_id);
        return new ResponseEntity<>("post deleted", HttpStatus.OK);
    }

    @PostMapping("/{user_id}/{post_id}/like")
    public ResponseEntity<String> likePost(@PathVariable int user_id, @PathVariable int post_id) {
        likePostUseCase.execute(post_id, user_id);
        return new ResponseEntity<>("liked", HttpStatus.CREATED);
    }

    @PostMapping("/{user_id}/{post_id}/comment")
    public ResponseEntity<String> commentPost(@PathVariable int user_id, @PathVariable int post_id, @RequestBody String chat) {
        commentPostUseCase.execute(post_id, chat, user_id);
        return new ResponseEntity<>("commented", HttpStatus.CREATED);
    }


}
