package com.proj.Facebook.controller;

import com.proj.Facebook.entity.Notification;
import com.proj.Facebook.security.CustomUserDetailsService;
import com.proj.Facebook.security.jwt.JwtService;
import com.proj.Facebook.usecases.NotificationUseCase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(NotificationControllerTest.PrincipalResolverConfiguration.class)
class NotificationControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private NotificationUseCase notificationUseCase;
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
    void getNotificationsReturnsCurrentUsersNotifications() throws Exception {
        when(notificationUseCase.getNotifications("bob")).thenReturn(List.of(
                new Notification(5L, 2L, 1L, Notification.Type.POST_LIKED, 10L, null, false)));

        mockMvc.perform(get("/notifications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[0].recipientId").value(2))
                .andExpect(jsonPath("$[0].actorId").value(1))
                .andExpect(jsonPath("$[0].type").value("POST_LIKED"))
                .andExpect(jsonPath("$[0].postId").value(10))
                .andExpect(jsonPath("$[0].read").value(false));

        verify(notificationUseCase).getNotifications("bob");
    }

    @Test
    void readNotificationPassesIdAndCurrentUsernameToUseCase() throws Exception {
        mockMvc.perform(put("/notifications/read").param("notificationId", "5"))
                .andExpect(status().isOk());

        verify(notificationUseCase).read(5L, "bob");
    }
}
