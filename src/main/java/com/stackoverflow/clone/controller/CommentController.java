package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.dto.VoteResponseDto;
import com.stackoverflow.clone.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@RequestMapping("/comment")
public class CommentController {
    private final CommentService commentService;

    @PostMapping("/saveOrUpdate")
    public String saveComment(@RequestParam(required = false) Long id,
                              @RequestParam Long postId,
                              @RequestParam Long redirectId,
                              @RequestParam(required = false) Long parentId,
                              @RequestParam String content,
                              Principal principal) {
        commentService.saveComment(id, postId, parentId, content, principal.getName());
        return "redirect:/post/view/" + redirectId;
    }

    @PostMapping("/delete/{id}")
    public String deleteComment(@PathVariable Long id,
                                // Use 'redirectId' to know where to go back to
                                @RequestParam Long redirectId) {

        commentService.deleteComment(id);
        return "redirect:/post/view/" + redirectId;
    }

    @PostMapping("/api/vote/{commentId}")
    @ResponseBody
    public ResponseEntity<?> voteOnComment(@PathVariable Long commentId, Principal principal) {
        if (principal == null) return ResponseEntity.status(401).build();
        try {
            VoteResponseDto response = commentService.toggleVote(commentId, principal);
            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}