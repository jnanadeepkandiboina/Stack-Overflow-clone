package com.stackoverflow.clone.dto;

import com.stackoverflow.clone.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class QuestionResponseDto {
    private Long id;
    private String title;
    private String excerpt;
    private String body;
    private String askedAgo;
    private String modifiedAgo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer viewCount;
    private Long authorId;
    private User author;
    private Integer authorReputation;
    private Integer voteCount;
    private List<String> tags;
    private Integer answersCount;
    private List<AnswerResponseDto> answers;
    private String userVote;
    private String status;
    private boolean hasAcceptedAnswer;

    private boolean saved;
    
}
