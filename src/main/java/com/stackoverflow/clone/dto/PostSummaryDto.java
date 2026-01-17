package com.stackoverflow.clone.dto;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PostSummaryDto {

    private Long id;
    private String title;
    private int score;
    private String postType;   // QUESTION / ANSWER
    private LocalDateTime createdAt;
    @Column(columnDefinition = "TEXT")
    private String excerpt;

    public PostSummaryDto(Long id, String title, int score, String postType, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.score = score;
        this.postType = postType;
        this.createdAt = createdAt;
    }
}
