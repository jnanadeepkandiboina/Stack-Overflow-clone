package com.stackoverflow.clone.repository;

import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.PostVote;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.enums.PostType;
import com.stackoverflow.clone.enums.VoteType;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PostVoteRepository extends JpaRepository<PostVote, Long> {
    @Query("SELECT v FROM PostVote v WHERE v.user.id = :userId AND v.post.id = :postId")
    Optional<PostVote> findByUserIdAndPostId(@Param("userId") Long userId, @Param("postId") Long postId);

    @Modifying
    @Query("DELETE FROM PostVote pv WHERE pv.post.id IN :postIds")
    void deleteAllByPostIdIn(List<Long> postIds);

    @Modifying
    @Transactional
    @Query("delete from PostVote v where v.post.id = :postId")
    void deleteByPostId(Long postId);

    long countByPostAuthorIdAndType(Long authorId, VoteType type);
    long countByUserIdAndType(Long userId, VoteType type);
    // ---------- REPUTATION EVENTS ----------
    @Query("""
    SELECT pv
    FROM PostVote pv
    JOIN pv.post p
    WHERE p.author = :user
    ORDER BY pv.createdAt DESC
""")
    List<PostVote> findReputationEvents(@Param("user") User user);


    // ---------- VOTE STATS ----------
    @Query("""
    SELECT COUNT(pv)
    FROM PostVote pv
    WHERE pv.user = :user AND pv.type = :type
""")
    long countByType(
            @Param("user") User user,
            @Param("type") VoteType type
    );

    @Query("""
    SELECT COUNT(pv)
    FROM PostVote pv
    WHERE pv.user = :user AND pv.post.postType = :postType
""")
    long countByPostType(
            @Param("user") User user,
            @Param("postType") PostType postType
    );

    @Query("""
    SELECT COUNT(pv)
    FROM PostVote pv
    WHERE pv.user = :user AND pv.createdAt >= :startOfWeek
""")
    long countVotesThisWeek(
            @Param("user") User user,
            @Param("startOfWeek") LocalDateTime startOfWeek
    );


}
