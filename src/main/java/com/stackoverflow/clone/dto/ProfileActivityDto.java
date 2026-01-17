package com.stackoverflow.clone.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter
public class ProfileActivityDto {

    private String activeTab;
    private List<ActivityItemDto> items;

}