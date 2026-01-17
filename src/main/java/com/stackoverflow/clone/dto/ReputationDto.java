package com.stackoverflow.clone.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ReputationDto {

    private int change;          // +10, -2
    private Long postId;
    private String postTitle;
    private LocalDateTime createdAt;
}
