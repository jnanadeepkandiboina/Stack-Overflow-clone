package com.stackoverflow.clone.service.impl;

import com.stackoverflow.clone.dto.*;
import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.SavePosts;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.entity.UserBadge;
import com.stackoverflow.clone.enums.PostType;
import com.stackoverflow.clone.enums.VoteType;
import com.stackoverflow.clone.repository.*;
import com.stackoverflow.clone.service.ProfileService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final UserBadgeRepository userBadgeRepository;
    private final PostVoteRepository postVoteRepository;
    private final SavePostsRepository savePostsRepository;

    @Override
    public UserProfileDto getProfile(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // ---------- BASIC STATS ----------
        long questions = postRepository.countByAuthorAndPostType(user, PostType.QUESTION);
        long answers = postRepository.countByAuthorAndPostType(user, PostType.ANSWER);
        long reached = postRepository.sumViewsByAuthor(user);

        // ---------- TOP POSTS ----------
        List<PostSummaryDto> topPosts = new ArrayList<>();
        for (Post post : postRepository.findTop5ByAuthorOrderByScoreDesc(user)) {
            topPosts.add(toPostSummary(post));
        }

        // ---------- QUESTIONS ----------
        List<PostSummaryDto> questionsList = new ArrayList<>();
        for (Post post : postRepository.findByAuthorAndPostTypeOrderByCreatedAtDesc(user, PostType.QUESTION)) {
            questionsList.add(toPostSummary(post));
        }

        // ---------- ANSWERS ----------
        List<PostSummaryDto> answersList = new ArrayList<>();
        for (Post post : postRepository.findByAuthorAndPostTypeOrderByCreatedAtDesc(user, PostType.ANSWER)) {
            answersList.add(toPostSummary(post));
        }

        // ---------- SAVED POSTS ----------
        List<PostSummaryDto> savedList = new ArrayList<>();
        List<SavePosts> savedPosts = savePostsRepository.findByUserOrderByCreatedAtDesc(user);
        for (SavePosts saved : savedPosts) {
            savedList.add(toPostSummary(saved.getPost()));
        }

        // ---------- BADGES ----------
        List<UserBadge> badges = userBadgeRepository.findByUser(user);

        // ---------- TOP TAGS ----------
        List<Object[]> rawTags = postRepository.findTopTagsWithScoreByUser(user);
        List<TopTagDto> topTags = new ArrayList<>();

        for (Object[] r : rawTags) {
            String tagName = (String) r[0];
            Long postCount = (Long) r[1];
            Long score = (Long) r[2];

            topTags.add(new TopTagDto(tagName, postCount, score, 0));
        }

        long totalPosts = topTags.stream()
                .mapToLong(TopTagDto::getPostCount)
                .sum();

        for (TopTagDto tag : topTags) {
            int percent = totalPosts == 0
                    ? 0
                    : (int) ((tag.getPostCount() * 100) / totalPosts);
            tag.setPercentage(percent);
        }

        // ---------- REPUTATION ----------
        List<ReputationDto> reputationHistory = new ArrayList<>();

        postVoteRepository.findReputationEvents(user).forEach(vote -> {
            int change = vote.getType() == VoteType.UPVOTE ? 10 : -2;

            reputationHistory.add(new ReputationDto(
                    change,
                    vote.getPost().getId(),
                    vote.getPost().getTitle(),
                    vote.getCreatedAt()
            ));
        });

        // ---------- VOTE STATS ----------
        LocalDateTime startOfWeek =
                LocalDate.now().with(DayOfWeek.MONDAY).atStartOfDay();

        VoteStatsDto voteStats = new VoteStatsDto(
                postVoteRepository.countByType(user, VoteType.UPVOTE),
                postVoteRepository.countByType(user, VoteType.DOWNVOTE),
                postVoteRepository.countByPostType(user, PostType.QUESTION),
                postVoteRepository.countByPostType(user, PostType.ANSWER),
                postVoteRepository.countVotesThisWeek(user, startOfWeek)
        );

        // ---------- FINAL DTO ----------
        return new UserProfileDto(
                user,
                questions,
                answers,
                reached,
                topPosts,
                badges,
                topTags,
                questionsList,
                answersList,
                savedList,
                reputationHistory,
                voteStats
        );
    }

    @Override
    public long getReached(User user) {
        return postRepository.sumViewsByAuthor(user);
    }

    // ---------- INLINE POST → DTO ----------
    private PostSummaryDto toPostSummary(Post post) {
        return new PostSummaryDto(
                post.getId(),
                post.getTitle(),
                post.getScore(),
                post.getPostType().name(),
                post.getCreatedAt()
        );
    }
}
