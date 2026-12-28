package com.proj.Facebook.repo;

import com.proj.Facebook.controller.dto.UsersDto;

import java.util.List;

public interface FriendsRepo {
    List<UsersDto> getFriends(long id);

    UsersDto addFriend(long senderId, long receiverId);

    UsersDto acceptFriendRequest(long id, long receiverId);

    UsersDto rejectFriendRequest(long id, long receiverId);


}
