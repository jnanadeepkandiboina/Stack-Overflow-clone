package com.stackoverflow.clone.repository;

import com.stackoverflow.clone.entity.Badge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BadgeRepository extends JpaRepository<Badge, Long> {
    List<Badge> findAllByOrderByPointsAsc();
    Optional<Badge> findByName(String badgeName);
}
