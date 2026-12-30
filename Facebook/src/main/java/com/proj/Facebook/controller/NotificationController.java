package com.proj.Facebook.controller;

import com.proj.Facebook.entity.Notification;
import com.proj.Facebook.usecases.NotificationUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationUseCase notificationUseCase;

    public NotificationController(NotificationUseCase notificationUseCase) {
        this.notificationUseCase = notificationUseCase;
    }

    @GetMapping("")
    ResponseEntity<List<Notification>> getNotification(@AuthenticationPrincipal UserDetails currentUser) {

        return new ResponseEntity<>(notificationUseCase.getNotifications(currentUser.getUsername()),HttpStatus.OK);
    }

    @PutMapping("/read")
    ResponseEntity<String> readNotification(@RequestParam long notificationId, @AuthenticationPrincipal UserDetails currentUser) {

        notificationUseCase.read(notificationId, currentUser.getUsername());

        return new ResponseEntity<>(HttpStatus.OK);
    }
}
