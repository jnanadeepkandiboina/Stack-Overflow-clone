package com.stackoverflow.clone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VoteStatsDto {

    private long upvotes;
    private long downvotes;

    private long questionVotes;
    private long answerVotes;

    private long thisWeek;
}
