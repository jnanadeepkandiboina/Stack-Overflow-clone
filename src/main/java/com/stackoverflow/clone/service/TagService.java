package com.stackoverflow.clone.service;

import com.stackoverflow.clone.dto.TagResponseDto;
import com.stackoverflow.clone.entity.Tag;
import java.util.*;

public interface TagService {
    public List<TagResponseDto> getAllTags();
}
