package com.proj.Facebook.controller;

import com.proj.Facebook.entity.Post;
import com.proj.Facebook.security.CustomUserDetailsService;
import com.proj.Facebook.security.jwt.JwtService;
import com.proj.Facebook.usecases.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PostsController.class)
@AutoConfigureMockMvc(addFilters = false)
class PostsControllerTests {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;
    @MockitoBean
    private JwtService jwtService;
    @MockitoBean
    private GetPostsUseCase getPostsUseCase;
    @MockitoBean
    private CreatePostUseCase createPostUseCase;
    @MockitoBean
    private UpdatePostUseCase updatePostUseCase;
    @MockitoBean
    private DeletePostUseCase deletePostUseCase;
    @MockitoBean
    private LikePostUseCase likePostUseCase;
    @MockitoBean
    private CommentPostUseCase commentPostUseCase;

    @Test
    void createPostReturnsCreated() throws Exception {
        mockMvc.perform(post("/posts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "id": 1,
                                  "content": "post",
                                  "userId": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().string("post is done"));

        verify(createPostUseCase).execute(argThat(post ->
                post.getContent().equals("post") && post.getUserId() == 1)
        );
    }

    @Test
    void getPostReturnsOk() throws Exception {
        Post post = new Post(7, "hello", 1);
        when(getPostsUseCase.execute(0, 1)).thenReturn(List.of(post));
        mockMvc.perform(get("/posts?page=0&size=1"))
                .andExpect(status().isOk())
                .andExpect(content().json(
                        """
                                [{
                                "content" : 'hello',
                                "userId" : 1
                                }]
                                """));
        verify(getPostsUseCase).execute(0, 1);
    }

    @Test
    void updatePostReturnsOk() throws Exception {
        Post updated = new Post(7, "goodbye", 1);
        mockMvc.perform(put("/posts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                          "id": 7,
                                          "content": "goodbye",
                                          "userId": 1
                                }
                                """))
                .andExpect(status().isOk());
        verify(updatePostUseCase).execute(argThat(post ->
                        post.getContent().equals("goodbye") && post.getUserId() == 1
                )
        );
    }

    @Test
    void deletePostReturnsOk() throws Exception {
        mockMvc.perform(delete("/posts/1/7"))
                .andExpect(status().isOk())
                .andExpect(content().string("post deleted"));
        verify(deletePostUseCase).execute(1, 7);
    }

    @Test
    void commentPostReturnCreated() throws Exception {
        mockMvc.perform(post("/posts/1/7/comment")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("hello"))
                .andExpect(status().isCreated())
                .andExpect(content().string("commented"));
        verify(commentPostUseCase).execute(7, "hello", 1);
    }

    @Test
    void likePostReturnCreated() throws Exception {
        mockMvc.perform(post("/posts/1/7/like"))
                .andExpect(status().isCreated())
                .andExpect(content().string("liked"));
        verify(likePostUseCase).execute(7, 1);

    }

}
