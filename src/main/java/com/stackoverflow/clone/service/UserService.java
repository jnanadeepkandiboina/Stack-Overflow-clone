package com.stackoverflow.clone.service;

import com.stackoverflow.clone.dto.UserListItemDto;
import com.stackoverflow.clone.dto.UserPublicProfileDto;
import com.stackoverflow.clone.entity.User;

import java.util.List;

public interface UserService {
    //    public UserProfileDto getProfile(Long id);
    User getUserByEmail(String email);
    void updateReputation(User user, int amount);
    void recalculateReputation(Long userId);
    List<UserListItemDto> getAllUsers();
    UserPublicProfileDto getPublicProfile(Long userId);
}
