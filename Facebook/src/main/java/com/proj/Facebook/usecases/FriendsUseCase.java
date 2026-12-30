package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Notification;
import com.proj.Facebook.entity.Post;
import com.proj.Facebook.entity.Users;
import com.proj.Facebook.controller.dto.UsersDto;
import com.proj.Facebook.repo.FriendsRepo;
import com.proj.Facebook.repo.UserRepo;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class FriendsUseCase {

    private final FriendsRepo friendsRepo;

    private final UserRepo userRepo;
    private final NotificationUseCase notificationUseCase;

    public FriendsUseCase(FriendsRepo friendsRepo, UserRepo userRepo, NotificationUseCase notificationUseCase) {
        this.friendsRepo = friendsRepo;
        this.userRepo = userRepo;
        this.notificationUseCase = notificationUseCase;
    }

    public List<UsersDto> getFriends(String username) {

        Users user = userRepo.getUserByUsername(username).orElseThrow();

        return friendsRepo.getFriends(user.getId());
    }

    public long addFriend(String username, long receiverId) {

        Users user = userRepo.getUserByUsername(username).orElseThrow();

        long friendRequestId = friendsRepo.addFriend(user.getId(), receiverId);

        notificationUseCase.save(receiverId, user.getId(), Notification.Type.FRIEND_REQUEST, null, friendRequestId);

        return friendRequestId;
    }

    public long acceptFriendRequest(String username, long senderId) {

        Users user = userRepo.getUserByUsername(username).orElseThrow();

        return friendsRepo.acceptFriendRequest(user.getId(), senderId);
    }

    public UsersDto rejectFriendRequest(String username, long senderId) {

        Users user = userRepo.getUserByUsername(username).orElseThrow();

        return friendsRepo.rejectFriendRequest(user.getId(), senderId);
    }

    public List<UsersDto> searchByName(String username) {

        return userRepo.searchByUsername(username);
    }
}
