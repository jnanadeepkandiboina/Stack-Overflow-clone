package com.stackoverflow.clone.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
@AllArgsConstructor
public class UserPublicProfileDto {

    private Long id;
    private String name;
    private int reputation;
    private LocalDateTime joinedAt;
    private String lastSeenLabel;

    private long questionCount;
    private long answerCount;

    private List<PostSummaryDto> questions;
    private List<PostSummaryDto> answers;

}
