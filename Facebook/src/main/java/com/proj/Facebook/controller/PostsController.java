package com.proj.Facebook.controller;

import com.proj.Facebook.controller.dto.PostDto;
import com.proj.Facebook.entity.Post;
import com.proj.Facebook.usecases.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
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
            list.add(new PostDto(p.getContent(), p.getUserId(),p.getImageUrl()));

        return new ResponseEntity<>(list, HttpStatus.OK);
    }

    @PostMapping("/{add}")
    public ResponseEntity<PostDto> createPost(@RequestBody PostDto postDto, @AuthenticationPrincipal UserDetails currentUser) {

        return new ResponseEntity<>(createPostUseCase.execute(postDto, currentUser), HttpStatus.CREATED);
    }

    @PutMapping("/{postId}")
    public ResponseEntity<PostDto> updatePost(@RequestBody PostDto postDto, @PathVariable long postId, @AuthenticationPrincipal UserDetails currentUser) {

        return new ResponseEntity<>(updatePostUseCase.execute(postId, postDto, currentUser), HttpStatus.OK);
    }

    @DeleteMapping("/{post_id}")
    public ResponseEntity<String> deletePost(@AuthenticationPrincipal UserDetails currentUser, @PathVariable long post_id) {

        deletePostUseCase.execute(currentUser, post_id);

        return new ResponseEntity<>("post deleted", HttpStatus.OK);
    }

    @PostMapping("/{post_id}/like")
    public ResponseEntity<String> likePost(@AuthenticationPrincipal UserDetails currentUser, @PathVariable long post_id) {

        likePostUseCase.execute(post_id, currentUser);

        return new ResponseEntity<>("liked", HttpStatus.CREATED);
    }

    @PostMapping("/{post_id}/comment")
    public ResponseEntity<String> commentPost(@AuthenticationPrincipal UserDetails currentUser, @PathVariable long post_id, @RequestBody String chat) {

        commentPostUseCase.execute(post_id, chat, currentUser);

        return new ResponseEntity<>("commented", HttpStatus.CREATED);
    }


}
