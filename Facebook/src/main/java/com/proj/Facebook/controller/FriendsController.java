package com.proj.Facebook.controller;

import com.proj.Facebook.controller.dto.UsersDto;
import com.proj.Facebook.usecases.FriendsUseCase;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/friends")
public class FriendsController {

    private final FriendsUseCase friendsUseCase;

    public FriendsController(FriendsUseCase friendsUseCase) {
        this.friendsUseCase = friendsUseCase;
    }

    @GetMapping("")
    public List<UsersDto> getFriends(@AuthenticationPrincipal UserDetails currentUser) {

        return friendsUseCase.getFriends(currentUser.getUsername());
    }

    @PostMapping("/add/{receiverId}")
    public ResponseEntity<Long> addFriend(@AuthenticationPrincipal UserDetails currentUser, @PathVariable long receiverId) {

        long friendRequestId = friendsUseCase.addFriend(currentUser.getUsername(), receiverId);

        return new ResponseEntity<>(friendRequestId, HttpStatus.CREATED);
    }

    @PutMapping("/accept/{senderId}")
    public ResponseEntity<Long> acceptFriendRequest(@AuthenticationPrincipal UserDetails currentUser, @PathVariable long senderId) {

        long friendRequestId = friendsUseCase.acceptFriendRequest(currentUser.getUsername(), senderId);

        return new ResponseEntity<>(friendRequestId, HttpStatus.OK);
    }

    @PutMapping("/reject/{senderId}")
    public ResponseEntity<UsersDto> rejectFriendRequest(@AuthenticationPrincipal UserDetails currentUser, @PathVariable long senderId) {

        UsersDto userDto = friendsUseCase.rejectFriendRequest(currentUser.getUsername(), senderId);

        return new ResponseEntity<>(userDto, HttpStatus.OK);
    }

    @GetMapping("/search")
    public List<UsersDto> search(@RequestParam String username) {

        return friendsUseCase.searchByName(username);
    }
}
