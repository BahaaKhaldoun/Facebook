package com.proj.Facebook.controller;

import com.proj.Facebook.controller.dto.UsersDto;
import com.proj.Facebook.security.CustomUserDetailsService;
import com.proj.Facebook.security.jwt.JwtService;
import com.proj.Facebook.usecases.FriendsUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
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

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FriendsController.class)
@AutoConfigureMockMvc(addFilters = false)
class FriendsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FriendsUseCase friendsUseCase;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private JwtService jwtService;

    private UserDetails currentUser;

    @BeforeEach
    void setUpAuthentication() {

        currentUser = User.withUsername("bob")
                .password("pw")
                .authorities("ROLE_USER")
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        currentUser, currentUser.getPassword(), currentUser.getAuthorities())
        );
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
    void searchReturnsMatchingUsers() throws Exception {

        when(friendsUseCase.searchByName("ali")).thenReturn(List.of(
                new UsersDto(20L, "alice"),
                new UsersDto(21L, "alicia")));

        mockMvc.perform(get("/friends/search").param("username", "ali"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(20))
                .andExpect(jsonPath("$[0].username").value("alice"))
                .andExpect(jsonPath("$[1].id").value(21))
                .andExpect(jsonPath("$[1].username").value("alicia"));

        verify(friendsUseCase).searchByName("ali");
    }

    @Test
    void addFriendReturnsUserAndStatusOk() throws Exception {

        UsersDto usersDto = new UsersDto(2L, "ali");

        when(friendsUseCase.addFriend("bob", 2L)).thenReturn(usersDto);

        mockMvc.perform(post("/friends/add/2"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath(".id").value(2))
                .andExpect(jsonPath(".username").value("ali"));

        verify(friendsUseCase).addFriend("bob", 2);
    }

    @Test
    void getFriendsReturnsListOfFriendsAndStatusCreated() throws Exception {

        UsersDto usersDto = new UsersDto(2L, "ali");

        when(friendsUseCase.getFriends(currentUser.getUsername())).thenReturn(List.of(usersDto));

        mockMvc.perform(get("/friends"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(2))
                .andExpect(jsonPath("$[0].username").value("ali"));

        verify(friendsUseCase).getFriends(currentUser.getUsername());
    }

    @Test
    void acceptFriendRequestReturnsFriendAndStatusOk() throws Exception {

        UsersDto usersDto = new UsersDto(2L, "ali");

        when(friendsUseCase.acceptFriendRequest("bob", 2)).thenReturn(usersDto);

        mockMvc.perform(put("/friends/accept/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(".id").value(2))
                .andExpect(jsonPath(".username").value(usersDto.username()));

        verify(friendsUseCase).acceptFriendRequest("bob", 2);
    }

    @Test
    void rejectFriendRequestReturnsFriendAndStatusOk() throws Exception {

        UsersDto usersDto = new UsersDto(2L, "ali");

        when(friendsUseCase.rejectFriendRequest("bob", 2)).thenReturn(usersDto);

        mockMvc.perform(put("/friends/reject/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath(".id").value(2))
                .andExpect(jsonPath(".username").value(usersDto.username()));

        verify(friendsUseCase).rejectFriendRequest("bob", 2);
    }
}
