package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.dto.VoteResponseDto;
import com.stackoverflow.clone.service.CommentService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api")
@AllArgsConstructor
public class CommentVoteController {
    private final CommentService commentService;

    @PostMapping("/comment/vote/{commentId}")
    public ResponseEntity<?> voteOnQuestionComment(@PathVariable Long commentId,
                                           Principal principal) {
        if (principal == null) return ResponseEntity.status(401).build();

        try {
            VoteResponseDto response = commentService.toggleVote(commentId, principal);
            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/answer/comment/vote/{commentId}")
    public ResponseEntity<?> voteOnAnswerComment(@PathVariable Long commentId, Principal principal) {
        if (principal == null) return ResponseEntity.status(401).build();

        try {
            VoteResponseDto response = commentService.toggleVote(commentId, principal);
            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}