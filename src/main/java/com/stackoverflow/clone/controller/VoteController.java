package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.dto.VoteResponseDto;
import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.PostVote;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.repository.PostRepository;
import com.stackoverflow.clone.repository.PostVoteRepository;
import com.stackoverflow.clone.repository.TagRepository;
import com.stackoverflow.clone.repository.UserRepository;
import com.stackoverflow.clone.service.PostService;
import com.stackoverflow.clone.service.VoteService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Optional;

@RestController
@RequestMapping("/api/vote")
@AllArgsConstructor
public class VoteController {
    private final VoteService voteService;

    @PostMapping("/{postId}")
    public ResponseEntity<VoteResponseDto> handleVote(@PathVariable Long postId,
                                                      @RequestParam String voteType,
                                                      Principal principal) {
        VoteResponseDto response = voteService.handleVote(postId, voteType, principal.getName());

        return ResponseEntity.ok(response);
    }
}