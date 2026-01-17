package com.stackoverflow.clone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VoteResponseDto {
    private Integer newVoteCount;
    private String userVoteStatus;
    private Boolean voted;
    private Integer voteCount;
    private int authorReputation;
}