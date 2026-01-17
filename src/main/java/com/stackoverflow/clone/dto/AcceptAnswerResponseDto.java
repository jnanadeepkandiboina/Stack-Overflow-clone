package com.stackoverflow.clone.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AcceptAnswerResponseDto {
    private String message;
    private int answerAuthorReputation;
}