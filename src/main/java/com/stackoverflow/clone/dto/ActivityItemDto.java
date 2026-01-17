package com.stackoverflow.clone.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
public class ActivityItemDto {
    private String type;
    private Long questionId;
    private String questionTitle;
    private Integer score;
    private LocalDateTime createdAt;
}
