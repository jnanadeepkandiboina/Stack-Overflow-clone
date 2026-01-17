package com.stackoverflow.clone.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UserListItemDto {
    private Long id;
    private String name;
    private int reputation;
    private long questionCount;
    private long answerCount;
    private long badgeCount;
    private String location;
}