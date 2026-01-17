package com.stackoverflow.clone.service;

import com.stackoverflow.clone.dto.CommentDto;
import com.stackoverflow.clone.dto.VoteResponseDto;

import java.security.Principal;
import java.util.List;

public interface CommentService {
    List<CommentDto> getCommentsByPostId(Long postId, String userEmail);

    void saveComment(Long id, Long postId, Long parentId, String content, String userEmail);

    VoteResponseDto toggleVote(Long commentId, Principal principal);

    void deleteComment(Long id);
}