package com.proj.Facebook.usecases;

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

    public FriendsUseCase(FriendsRepo friendsRepo, UserRepo userRepo) {
        this.friendsRepo = friendsRepo;
        this.userRepo = userRepo;
    }

    public List<UsersDto> getFriends(String username) {
        Users user = userRepo.getUserByUsername(username).orElseThrow();
        return friendsRepo.getFriends(user.getId());
    }

    public UsersDto addFriend(String username, long receiverId) {
        Users user = userRepo.getUserByUsername(username).orElseThrow();
        return friendsRepo.addFriend(user.getId(), receiverId);
    }

    public UsersDto acceptFriendRequest(String username, long senderId) {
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
