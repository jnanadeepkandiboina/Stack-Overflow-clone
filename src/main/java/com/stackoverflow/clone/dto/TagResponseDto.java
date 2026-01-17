package com.stackoverflow.clone.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.*;

@Setter
@Getter
public class TagResponseDto {
    public Long id;
    public String name;
    public String description;
    public List<PostSummaryDto> posts = new ArrayList<>();
}
