package com.proj.Facebook.repo;

import com.proj.Facebook.entity.Users;
import com.proj.Facebook.controller.dto.UsersDto;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepo {

    Optional<Users> getUserByUsername(String username);

    Users register(String username, String password);

    Users getUserById(long id);

    List<UsersDto> searchByUsername(String username);
}
