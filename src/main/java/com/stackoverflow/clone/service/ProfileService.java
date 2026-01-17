package com.stackoverflow.clone.service;

import com.stackoverflow.clone.dto.UserProfileDto;
import com.stackoverflow.clone.entity.User;

public interface ProfileService {
    UserProfileDto getProfile(String email);
    long getReached(User user);
}
