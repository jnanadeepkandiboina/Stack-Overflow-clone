package com.stackoverflow.clone.service;

import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.User;

import java.util.List;

public interface SavePostService {
    boolean toggleSave(Long postId, User currentUser);

    List<Post> getSavedQuestions(User user);

    boolean isSaved(Long postId, User currentUser);
}
