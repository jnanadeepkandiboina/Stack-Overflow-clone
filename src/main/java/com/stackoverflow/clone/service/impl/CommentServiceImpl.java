package com.stackoverflow.clone.service.impl;

import com.stackoverflow.clone.dto.CommentDto;
import com.stackoverflow.clone.dto.VoteResponseDto;
import com.stackoverflow.clone.entity.*;
import com.stackoverflow.clone.enums.PostType;
import com.stackoverflow.clone.repository.*;
import com.stackoverflow.clone.service.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CommentVoteRepository commentVoteRepository;

    @Override
    public List<CommentDto> getCommentsByPostId(Long postId, String userEmail) {
        List<Comment> comments = commentRepository.findByPostIdAndParentIsNullOrderByCreatedAtAsc(postId);

        User currentUser = userRepository.findByEmail(userEmail).orElse(null);

        List<CommentDto> result = new ArrayList<>();
        for (Comment c : comments) {
            result.add(toDto(c, currentUser));
        }
        return result;
    }

    private CommentDto toDto(Comment comment, User currentUser) {
        if (comment == null) return null;

        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setContent(comment.getContent());

        if (comment.getAuthor() != null) {
            dto.setAuthorName(comment.getAuthor().getName());
        } else {
            dto.setAuthorName("Anonymous");
        }

        dto.setVoteCount(commentVoteRepository.countByCommentIdAndRevokedFalse(comment.getId()));

        if (currentUser != null) {
            boolean hasVoted = commentVoteRepository
                    .findByCommentIdAndUser(comment.getId(), currentUser)
                    .map(vote -> !vote.isRevoked())
                    .orElse(false);
            dto.setUserVoted(hasVoted);
        }

        List<CommentDto> replyDtos = new ArrayList<>();
        if (comment.getReplies() != null) {
            for (Comment reply : comment.getReplies()) {
                CommentDto rd = toDto(reply, currentUser);
                if (rd != null) {
                    replyDtos.add(rd);
                }
            }
        }
        dto.setReplies(replyDtos);
        return dto;
    }

    @Override
    @Transactional
    public void saveComment(Long id, Long postId, Long parentId, String content, String userEmail) {
        Comment comment;
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

//        if (post.getPostType() == PostType.QUESTION && parentId != null) {
//            throw new IllegalArgumentException("Nested comments are not allowed on Questions.");
//        }

        if (id != null && id != 0) {
            comment = commentRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Comment not found"));
            comment.setContent(content);
        } else {
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            comment = new Comment();
            comment.setContent(content);
            comment.setAuthor(user);
            comment.setPost(post);

            if (parentId != null) {
                Comment parent = commentRepository.findById(parentId)
                        .orElseThrow(() -> new RuntimeException("Parent not found"));
                comment.setParent(parent);
            }
        }
        commentRepository.save(comment);
    }

    @Transactional
    public void deleteComment(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Comment not found"));
        commentRepository.delete(comment);
    }

    @Override
    @Transactional
    public VoteResponseDto toggleVote(Long commentId, Principal principal) {
        String userEmail = principal.getName();
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new RuntimeException("Comment not found"));

        Optional<CommentVote> existingVoteOpt = commentVoteRepository
                .findByCommentIdAndUser(commentId, currentUser);

        boolean isVoted;
        if (existingVoteOpt.isPresent()) {
            CommentVote existingVote = existingVoteOpt.get();
            if (existingVote.isRevoked()) {
                throw new IllegalStateException("You've already undone your vote on this comment;" +
                        " you cannot upvote it again.");
            } else {
                existingVote.setRevoked(true);
                commentVoteRepository.save(existingVote);
                isVoted = false;
            }
        } else {
            CommentVote newVote = new CommentVote();
            newVote.setComment(comment);
            newVote.setUser(currentUser);
            newVote.setRevoked(false);
            commentVoteRepository.save(newVote);
            isVoted = true;
        }

        VoteResponseDto response = new VoteResponseDto();
        response.setVoted(isVoted);
        response.setVoteCount(commentVoteRepository.countByCommentIdAndRevokedFalse(commentId));
        return response;
    }
}