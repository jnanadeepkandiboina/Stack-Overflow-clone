package com.stackoverflow.clone.dto;

import com.stackoverflow.clone.entity.User;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class AnswerResponseDto {
    private Long id;
    private String body;
    private Integer voteCount;
    private LocalDateTime createdAt;
    private User author;
    private String userVote;
    private boolean acceptedAnswer;
    private List<CommentDto> comments;
    private boolean owner;
}