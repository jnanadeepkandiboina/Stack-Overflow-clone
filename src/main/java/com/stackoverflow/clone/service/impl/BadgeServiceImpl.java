package com.stackoverflow.clone.service.impl;

import com.stackoverflow.clone.entity.Badge;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.entity.UserBadge;
import com.stackoverflow.clone.repository.BadgeRepository;
import com.stackoverflow.clone.repository.UserBadgeRepository;
import com.stackoverflow.clone.service.BadgeService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class BadgeServiceImpl implements BadgeService {
    private final BadgeRepository badgeRepository;
    private final UserBadgeRepository userBadgeRepository;

    @Transactional
    public void evaluateBadges(User user) {
        int reputation = user.getReputation();

        List<Badge> badges = badgeRepository.findAllByOrderByPointsAsc();

        for (Badge badge : badges) {
            if (reputation >= badge.getPoints()) {

                boolean alreadyAwarded =
                        userBadgeRepository.existsByUserAndBadge(user, badge);

                if (!alreadyAwarded) {
                    UserBadge ub = new UserBadge();
                    ub.setUser(user);
                    ub.setBadge(badge);
                    ub.setAwardedAt(LocalDateTime.now());
                    userBadgeRepository.save(ub);
                }
            }
        }
    }
}

