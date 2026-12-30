package com.proj.Facebook.controller;

import com.proj.Facebook.entity.Post;
import com.proj.Facebook.controller.dto.PostDto;
import com.proj.Facebook.security.CustomUserDetailsService;
import com.proj.Facebook.security.jwt.JwtService;
import com.proj.Facebook.usecases.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PostsController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(PostsControllerTests.PrincipalResolverConfiguration.class)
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

    private UserDetails currentUser;

    @BeforeEach
    void setUpAuthentication() {
        currentUser = User.withUsername("owner").password("pw").roles("USER").build();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        currentUser, currentUser.getPassword(), currentUser.getAuthorities()));
    }

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @TestConfiguration
    static class PrincipalResolverConfiguration implements WebMvcConfigurer {
        @Override
        public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
            resolvers.add(new AuthenticationPrincipalArgumentResolver());
        }
    }

    @Test
    void createPostReturnsCreated() throws Exception {
        PostDto response = new PostDto("post", 1, "https://example.test/post-image.jpg");
        when(createPostUseCase.execute(argThat(post -> post.getContent().equals("post")
                        && post.getImageUrl().equals("https://example.test/post-image.jpg")), eq(currentUser)))
                .thenReturn(response);

        mockMvc.perform(post("/posts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "content": "post",
                                  "userId": 1,
                                  "imageUrl": "https://example.test/post-image.jpg"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(content().json("""
                        {"content":"post","userId":1,"imageUrl":"https://example.test/post-image.jpg"}
                        """));

        verify(createPostUseCase).execute(argThat(post ->
                post.getContent().equals("post")
                        && post.getUserId() == 1
                        && post.getImageUrl().equals("https://example.test/post-image.jpg")),
                eq(currentUser)
        );
    }

    @Test
    void getPostReturnsOk() throws Exception {
        Post post = new Post("hello", 1, "https://example.test/feed-image.jpg");
        when(getPostsUseCase.execute(0, 1)).thenReturn(List.of(post));
        mockMvc.perform(get("/posts?page=0&size=1"))
                .andExpect(status().isOk())
                .andExpect(content().json(
                        """
                                [{
                                "content" : 'hello',
                                "userId" : 1,
                                "imageUrl" : 'https://example.test/feed-image.jpg'
                                }]
                                """));
        verify(getPostsUseCase).execute(0, 1);
    }

    @Test
    void updatePostUsesPostIdAndCurrentUser() throws Exception {
        PostDto postDto = new PostDto("goodbye", 1, "https://example.test/updated-image.jpg");
        when(updatePostUseCase.execute(eq(1L), argThat(requestDto ->
                requestDto.getContent().equals("goodbye")
                        && requestDto.getImageUrl().equals("https://example.test/updated-image.jpg")), eq(currentUser)))
                .thenReturn(postDto);

        mockMvc.perform(put("/posts/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"content":"goodbye","userId":1,"imageUrl":"https://example.test/updated-image.jpg"}
                                """))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"content":"goodbye","userId":1,"imageUrl":"https://example.test/updated-image.jpg"}
                        """));

        verify(updatePostUseCase).execute(eq(1L),
                argThat(requestDto -> requestDto.getContent().equals("goodbye")),
                eq(currentUser));
    }

    @Test
    void deletePostReturnsOk() throws Exception {
        mockMvc.perform(delete("/posts/7"))
                .andExpect(status().isOk())
                .andExpect(content().string("post deleted"));
        verify(deletePostUseCase).execute(currentUser, 7L);
    }

    @Test
    void commentPostReturnCreated() throws Exception {
        mockMvc.perform(post("/posts/7/comment")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("hello"))
                .andExpect(status().isCreated())
                .andExpect(content().string("commented"));
        verify(commentPostUseCase).execute(7, "hello", currentUser);
    }

    @Test
    void likePostReturnCreated() throws Exception {
        mockMvc.perform(post("/posts/7/like"))
                .andExpect(status().isCreated())
                .andExpect(content().string("liked"));
        verify(likePostUseCase).execute(7, currentUser);

    }

}
