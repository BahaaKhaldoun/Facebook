package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Users;
import com.proj.Facebook.controller.dto.UsersDto;
import com.proj.Facebook.repo.FriendsRepo;
import com.proj.Facebook.repo.UserRepo;
import com.proj.Facebook.usecases.FriendsUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FriendsUseCaseTest {
    @Mock
    private FriendsRepo friendsRepo;
    @Mock
    private UserRepo userRepo;

    private FriendsUseCase friendsUseCase;

    @BeforeEach
    void setUp() {
        friendsUseCase = new FriendsUseCase(friendsRepo, userRepo);
    }

    private Users currentUser() {
        return new Users(10L, "alice", "password");
    }

    @Test
    void getFriendsFindsCurrentUserAndReturnsTheirFriends() {
        UsersDto bob = new UsersDto(20L, "bob");
        when(userRepo.getUserByUsername("alice")).thenReturn(Optional.of(currentUser()));
        when(friendsRepo.getFriends(10L)).thenReturn(List.of(bob));

        List<UsersDto> result = friendsUseCase.getFriends("alice");

        assertThat(result).containsExactly(bob);
        verify(friendsRepo).getFriends(10L);
    }

    @Test
    void addFriendPassesCurrentUserAndReceiverIdsToRepository() {
        UsersDto resultUser = new UsersDto(10L, "alice");
        when(userRepo.getUserByUsername("alice")).thenReturn(Optional.of(currentUser()));
        when(friendsRepo.addFriend(10L, 20L)).thenReturn(resultUser);

        assertThat(friendsUseCase.addFriend("alice", 20L)).isEqualTo(resultUser);

        verify(friendsRepo).addFriend(10L, 20L);
    }

    @Test
    void acceptFriendRequestPassesCurrentUserAndSenderIdsToRepository() {
        UsersDto sender = new UsersDto(20L, "bob");
        when(userRepo.getUserByUsername("alice")).thenReturn(Optional.of(currentUser()));
        when(friendsRepo.acceptFriendRequest(10L, 20L)).thenReturn(sender);

        assertThat(friendsUseCase.acceptFriendRequest("alice", 20L)).isEqualTo(sender);

        verify(friendsRepo).acceptFriendRequest(10L, 20L);
    }

    @Test
    void rejectFriendRequestPassesCurrentUserAndSenderIdsToRepository() {
        UsersDto sender = new UsersDto(20L, "bob");
        when(userRepo.getUserByUsername("alice")).thenReturn(Optional.of(currentUser()));
        when(friendsRepo.rejectFriendRequest(10L, 20L)).thenReturn(sender);

        assertThat(friendsUseCase.rejectFriendRequest("alice", 20L)).isEqualTo(sender);

        verify(friendsRepo).rejectFriendRequest(10L, 20L);
    }

    @Test
    void searchByNamePassesSearchTextToUserRepoAndReturnsMatches() {
        List<UsersDto> matches = List.of(
                new UsersDto(20L, "alice"),
                new UsersDto(21L, "alicia"));
        when(userRepo.searchByUsername("ali")).thenReturn(matches);

        List<UsersDto> result = friendsUseCase.searchByName("ali");

        assertThat(result).containsExactlyElementsOf(matches);
        verify(userRepo).searchByUsername("ali");
    }

    @Test
    void throwsWhenCurrentUsernameDoesNotExist() {
        when(userRepo.getUserByUsername("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> friendsUseCase.getFriends("missing"))
                .isInstanceOf(java.util.NoSuchElementException.class);
    }
}
