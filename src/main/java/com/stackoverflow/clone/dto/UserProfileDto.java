package com.stackoverflow.clone.dto;

import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.entity.UserBadge;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserProfileDto {

    private User user;

    private long questions;
    private long answers;
    private long reached;

    private List<PostSummaryDto> topPosts;
    private List<UserBadge> badges;
    private List<TopTagDto> topTags;

    private List<PostSummaryDto> questionsList;
    private List<PostSummaryDto> answersList;
    private List<PostSummaryDto> savedList;

    private List<ReputationDto> reputationHistory;
    private VoteStatsDto voteStats;
}
