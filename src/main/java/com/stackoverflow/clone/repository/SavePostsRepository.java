package com.stackoverflow.clone.repository;

import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.SavePosts;
import com.stackoverflow.clone.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SavePostsRepository extends JpaRepository<SavePosts, Long> {

    boolean existsByUserAndPost(User user, Post post);

    Optional<SavePosts> findByUserAndPost(User user, Post post);

    List<SavePosts> findByUserOrderByCreatedAtDesc(User user);

    long countByPost(Post post);
}
