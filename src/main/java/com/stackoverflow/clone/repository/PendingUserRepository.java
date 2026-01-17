package com.stackoverflow.clone.repository;

import com.stackoverflow.clone.entity.PendingUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PendingUserRepository extends JpaRepository<PendingUser, Long> {
    public PendingUser findByEmail(String email);
}
