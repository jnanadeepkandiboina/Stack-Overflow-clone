package com.stackoverflow.clone.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class TopTagDto {
    private String name;
    private long postCount;
    private long score;
    private int percentage;
}
