package com.proj.Facebook.usecases;

import com.proj.Facebook.entity.Comment;
import com.proj.Facebook.repo.CommentRepo;
import com.proj.Facebook.usecases.CommentPostUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CommentPostUseCaseTest {
    @Mock
    CommentRepo repo;

    @InjectMocks
    CommentPostUseCase commentPostUseCase;

    @Test
    void commentPostUseCaseTest() {
        // given, when, then
        Comment comment = new Comment("", 1, 1);

        when(repo.commentPost(comment)).thenReturn(comment);

        commentPostUseCase.execute(comment.post_id(), comment.chat(), comment.userId());

        verify(repo).commentPost(comment);
    }
}
