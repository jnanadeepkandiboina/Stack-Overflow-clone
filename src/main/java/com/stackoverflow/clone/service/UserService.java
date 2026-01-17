package com.stackoverflow.clone.service;

import com.stackoverflow.clone.dto.UserProfileDto;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.entity.UserBadge;

import java.util.List;

public interface UserService {
//    public UserProfileDto getProfile(Long id);
    User getUserByEmail(String email);
    void updateReputation(User user, int amount);
    void recalculateReputation(Long userId);
}
