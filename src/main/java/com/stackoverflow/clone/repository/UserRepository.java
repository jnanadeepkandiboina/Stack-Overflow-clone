package com.stackoverflow.clone.repository;

import com.stackoverflow.clone.dto.UserListItemDto;
import com.stackoverflow.clone.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String mail);

    @Query("""
    SELECT new com.stackoverflow.clone.dto.UserListItemDto(
        u.id,
        u.name,
        u.reputation,
        SUM(CASE WHEN p.postType = 'QUESTION' THEN 1 ELSE 0 END),
        SUM(CASE WHEN p.postType = 'ANSWER' THEN 1 ELSE 0 END),
        COUNT(DISTINCT ub.id),
        u.location
    )
    FROM User u
    LEFT JOIN Post p ON p.author = u
    LEFT JOIN UserBadge ub ON ub.user = u
    GROUP BY u.id, u.name, u.reputation, u.location
    ORDER BY u.reputation DESC
    """)
    List<UserListItemDto> findAllUsersForList();
}
