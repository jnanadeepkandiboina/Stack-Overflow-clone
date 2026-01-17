package com.stackoverflow.clone.service.impl;

import com.stackoverflow.clone.dto.VoteResponseDto;
import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.PostVote;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.enums.VoteType;
import com.stackoverflow.clone.repository.PostRepository;
import com.stackoverflow.clone.repository.PostVoteRepository;
import com.stackoverflow.clone.repository.UserRepository;
import com.stackoverflow.clone.service.UserService;
import com.stackoverflow.clone.service.VoteService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@AllArgsConstructor
@Service
public class VoteServiceImpl implements VoteService {
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final PostVoteRepository postVoteRepository;
    private final UserService userService;

    @Override
    @Transactional
    public VoteResponseDto handleVote(Long postId, String voteType, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if (post.getAuthor().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot vote on your own post");
        }

        VoteType newVoteType = voteType.equalsIgnoreCase("up")
                ? VoteType.UPVOTE : VoteType.DOWNVOTE;

        Optional<PostVote> existingVoteOpt = postVoteRepository
                .findByUserIdAndPostId(user.getId(), post.getId());

        if (existingVoteOpt.isPresent()) {
            PostVote existingVote = existingVoteOpt.get();

            if (existingVote.getType() == newVoteType) {
                postVoteRepository.delete(existingVote);

                if (newVoteType == VoteType.UPVOTE) {
                    post.setScore(post.getScore() - 1);
                } else {
                    post.setScore(post.getScore() + 1);
                }
            } else {
                existingVote.setType(newVoteType);
                postVoteRepository.save(existingVote);

                if (newVoteType == VoteType.UPVOTE) {
                    post.setScore(post.getScore() + 2);
                } else {
                    post.setScore(post.getScore() - 2);
                }
            }
        } else {
            PostVote newVote = new PostVote();
            newVote.setPost(post);
            newVote.setUser(user);
            newVote.setType(newVoteType);
            postVoteRepository.save(newVote);

            if (newVoteType == VoteType.UPVOTE) {
                post.setScore(post.getScore() + 1);
            } else {
                post.setScore(post.getScore() - 1);
            }
        }

        postRepository.save(post);

        userService.recalculateReputation(post.getAuthor().getId());
        userService.recalculateReputation(user.getId());

        String status = "NONE";
        Optional<PostVote> updatedVote = postVoteRepository
                .findByUserIdAndPostId(user.getId(), post.getId());
        if (updatedVote.isPresent()) {
            status = updatedVote.get().getType().toString();
        }

        User freshAuthor = userRepository.findById(post.getAuthor().getId())
                .orElse(post.getAuthor());

        VoteResponseDto response = new VoteResponseDto();
        response.setNewVoteCount(post.getScore());
        response.setUserVoteStatus(status);
        response.setAuthorReputation(freshAuthor.getReputation());

        return response;
    }
}