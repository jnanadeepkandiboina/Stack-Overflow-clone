package com.stackoverflow.clone.repository;

import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.enums.PostStatus;
import com.stackoverflow.clone.enums.PostType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findAllByPostType(PostType postType);

    List<Post> findByParentIdAndPostTypeOrderByCreatedAtDesc(Long parentId, PostType type);

    @Query("SELECT p FROM Post p where p.postType = 'QUESTION' AND " +
            "(LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.body) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Post> searchByKeyword(String keyword);

    @Query("SELECT p FROM Post p JOIN p.tags t WHERE " +
            "p.postType = 'QUESTION' AND LOWER(t.name) = LOWER(:tag)")
    List<Post> searchByTag(String tag);

    @Query("SELECT p FROM Post p WHERE p.parent.id = :questionId AND p.postType = 'ANSWER' " +
            "ORDER BY p.isAcceptedAnswer DESC, p.createdAt DESC")
    List<Post> findAnswersByQuestionId(Long questionId);

    List<Post> findByPostTypeOrderByCreatedAtDesc(PostType postType);
    List<Post> findByPostStatusAndPostType(PostStatus postStatus, PostType postType);
    List<Post> findByPostTypeAndAnswersIsEmpty(PostType postType);
    List<Post> findByPostTypeOrderByScoreDesc(PostType postType);
    List<Post> findByPostTypeAndCreatedAtAfter(PostType postType, LocalDateTime date);
    long countByAuthorAndPostType(User author, PostType postType);
    List<Post> findTop5ByAuthorOrderByScoreDesc(User author);

    @Query("""
       select coalesce(sum(p.viewCount), 0)
       from Post p
       where p.author = :user
    """)
    long sumViewsByAuthor(@Param("user") User user);

    @Query("""
        SELECT t.name, COUNT(p.id)
        FROM Post p
        JOIN p.tags t
        WHERE p.author = :user
        GROUP BY t.name
        ORDER BY COUNT(p.id) DESC
    """)
    List<Object[]> findTopTagsByUser(@Param("user") User user);

    @Query("""
        SELECT t.name,
               COUNT(p.id),
               COALESCE(SUM(p.score), 0)
        FROM Post p
        JOIN p.tags t
        WHERE p.author = :user
        GROUP BY t.name
        ORDER BY COUNT(p.id) DESC
    """)
    List<Object[]> findTopTagsWithScoreByUser(@Param("user") User user);

    long countByAuthorIdAndIsAcceptedAnswerTrueAndPostType(Long authorId, PostType postType);

    List<Post> findByAuthorAndPostTypeOrderByCreatedAtDesc(User user, PostType postType);

    public Post findByTitle(String title);
}
