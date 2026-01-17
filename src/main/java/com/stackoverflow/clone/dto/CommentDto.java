package com.stackoverflow.clone.dto;

import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CommentDto {
    private Long id;
    private String content;
    private String authorName;
    private LocalDateTime createdAt;
    private Integer voteCount;
    private Boolean userVoted;
    private List<CommentDto> replies;
}