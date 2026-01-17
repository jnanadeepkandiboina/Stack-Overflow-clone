package com.stackoverflow.clone.repository;

import com.stackoverflow.clone.entity.Badge;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.entity.UserBadge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserBadgeRepository extends JpaRepository<UserBadge, Long> {
    boolean existsByUserAndBadge(User user, Badge badge);
    List<UserBadge> findByUser(User user);
}
