package com.stackoverflow.clone.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class QuestionRequestDto {
    private Long id;
    private String title;
    private String body;
    private String tags;
    private String author;
}
