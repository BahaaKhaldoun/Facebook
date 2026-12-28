package com.proj.Facebook.controller.exception.handler;

import com.proj.Facebook.exceptions.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ExceptionsHandler {

    // todo: handle custom exceptions and return the right response **

    @ExceptionHandler(Exception.class)
    public static ResponseEntity<String> handle(Exception e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    @ExceptionHandler(PostNotFoundException.class)
    public static ResponseEntity<String> handle(PostNotFoundException e) {
        return new ResponseEntity<>("post is not found in the system", HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(PostArgumentsException.class)
    public static ResponseEntity<String> handle(PostArgumentsException e) {
        return new ResponseEntity<>("there is a mistake in one of the fields of the post", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(PostLikedException.class)
    public static ResponseEntity<String> handle(PostLikedException e) {
        return new ResponseEntity<>("the post is already liked", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(PostCommentedException.class)
    public static ResponseEntity<String> handle(PostCommentedException e) {
        return new ResponseEntity<>("the post is already commented", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(UserNameAlreadyExistsException.class)
    public static ResponseEntity<String> handle(UserNameAlreadyExistsException e) {
        return new ResponseEntity<>("user name already exits", HttpStatus.CONFLICT);
    }

}
