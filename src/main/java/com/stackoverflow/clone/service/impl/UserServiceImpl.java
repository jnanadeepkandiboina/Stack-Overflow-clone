package com.stackoverflow.clone.service.impl;

import com.stackoverflow.clone.dto.BadgeDto;
import com.stackoverflow.clone.dto.PostSummaryDto;
import com.stackoverflow.clone.dto.UserListItemDto;
import com.stackoverflow.clone.dto.UserPublicProfileDto;
import com.stackoverflow.clone.entity.Badge;
import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.enums.PostType;
import com.stackoverflow.clone.enums.VoteType;
import com.stackoverflow.clone.repository.PostRepository;
import com.stackoverflow.clone.repository.PostVoteRepository;
import com.stackoverflow.clone.repository.UserRepository;
import com.stackoverflow.clone.service.BadgeService;
import com.stackoverflow.clone.service.UserService;
import com.stackoverflow.clone.utils.TimeUtilities;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@AllArgsConstructor
@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final PostVoteRepository postVoteRepository;
    private final BadgeService badgeService;

    private BadgeDto toDto(Badge badge) {
        if (badge == null) return null;

        return BadgeDto.builder()
                .id(badge.getId())
                .name(badge.getName())
                .build();
    }

    private List<BadgeDto> toDtoList(Collection<Badge> badges) {
        if (badges == null) return List.of();

        List<BadgeDto> result = new ArrayList<>();
        for (Badge badge : badges) {
            result.add(toDto(badge));
        }

        return result;
    }

    private PostSummaryDto toPostSummary(Post post) {
        return new PostSummaryDto(
                post.getId(),
                post.getTitle(),
                post.getScore(),
                post.getPostType().name(),
                post.getCreatedAt()
        );
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    @Override
    @Transactional
    public void updateReputation(User user, int amount) {
        int newReputation = user.getReputation() + amount;

        if (newReputation < 1) {
            newReputation = 1;
        }

        user.setReputation(newReputation);
        User savedUser = userRepository.save(user);

        badgeService.evaluateBadges(savedUser);
    }

    @Override
    @Transactional
    public void recalculateReputation(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        long upvotesReceived = postVoteRepository.countByPostAuthorIdAndType(userId, VoteType.UPVOTE);
        long downvotesReceived = postVoteRepository.countByPostAuthorIdAndType(userId, VoteType.DOWNVOTE);
        long acceptedAnswers = postRepository
                .countByAuthorIdAndIsAcceptedAnswerTrueAndPostType(userId, PostType.ANSWER);
        long downvotesCast = postVoteRepository.countByUserIdAndType(userId, VoteType.DOWNVOTE);

        int newScore = 1
                + (int)(upvotesReceived * 10)
                + (int)(downvotesReceived * -2)
                + (int)(acceptedAnswers * 15)
                - (int)(downvotesCast * 1);

        if (newScore < 1) {
            newScore = 1;
        }

        user.setReputation(newScore);
        userRepository.save(user);

        badgeService.evaluateBadges(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserListItemDto> getAllUsers() {
        return userRepository.findAllUsersForList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserPublicProfileDto getPublicProfile(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        long questions = postRepository.countByAuthorAndPostType(user, PostType.QUESTION);
        long answers = postRepository.countByAuthorAndPostType(user, PostType.ANSWER);

        List<PostSummaryDto> questionDtos =
                postRepository.findByAuthorAndPostTypeOrderByCreatedAtDesc(user, PostType.QUESTION)
                        .stream().map(this::toPostSummary).toList();

        List<PostSummaryDto> answerDtos =
                postRepository.findByAuthorAndPostTypeOrderByCreatedAtDesc(user, PostType.ANSWER)
                        .stream().map(this::toPostSummary).toList();

        return new UserPublicProfileDto(
                user.getId(),
                user.getName(),
                user.getReputation(),
                user.getCreatedAt(),
                TimeUtilities.lastSeenLabel(user.getLastSeenAt()),
                questions,
                answers,
                questionDtos,
                answerDtos
        );
    }
}