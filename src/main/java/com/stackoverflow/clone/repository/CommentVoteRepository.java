package com.stackoverflow.clone.repository;

import com.stackoverflow.clone.entity.Comment;
import com.stackoverflow.clone.entity.CommentVote;
import com.stackoverflow.clone.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CommentVoteRepository extends JpaRepository<CommentVote, Long> {
    int countByCommentIdAndRevokedFalse(Long commentId);
    Optional<CommentVote> findByCommentIdAndUser(Long commentId, User user);
}