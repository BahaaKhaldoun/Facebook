package com.proj.Facebook.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Users {
    long id;
    String username;
    String password;

    public Users(String username, String password) {
        this.username = username;
        this.password = password;
    }
}
