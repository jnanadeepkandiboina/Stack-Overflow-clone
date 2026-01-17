package com.stackoverflow.clone.service;

import com.stackoverflow.clone.dto.VoteResponseDto;

public interface VoteService {
    VoteResponseDto handleVote(Long postId, String voteType, String userEmail);
}
