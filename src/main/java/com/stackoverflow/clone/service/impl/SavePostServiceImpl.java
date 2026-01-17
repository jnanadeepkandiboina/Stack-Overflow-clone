package com.stackoverflow.clone.service.impl;

import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.SavePosts;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.enums.PostStatus;
import com.stackoverflow.clone.enums.PostType;
import com.stackoverflow.clone.repository.PostRepository;
import com.stackoverflow.clone.repository.SavePostsRepository;
import com.stackoverflow.clone.service.SavePostService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SavePostServiceImpl implements SavePostService {

    private final PostRepository postRepository;
    private final SavePostsRepository savePostsRepository;

    @Override
    @Transactional
    public boolean toggleSave(Long postId, User currentUser){
        if (currentUser == null) {
            throw new IllegalStateException("User must be authenticated");
        }

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new EntityNotFoundException("Post not found"));

        if (post.getPostStatus() == PostStatus.DELETED) {
            throw new IllegalStateException("Cannot save a closed post");
        }

        if (post.getPostType() != PostType.QUESTION) {
            throw new IllegalStateException("Cannot save a non-question post");
        }

        Optional<SavePosts> saved = savePostsRepository.findByUserAndPost(currentUser, post);

        if (saved.isPresent()){
            savePostsRepository.delete(saved.get());
            return false;
        }

        SavePosts savePosts = new SavePosts();
        savePosts.setUser(currentUser);
        savePosts.setPost(post);
        savePostsRepository.save(savePosts);
        return true;

    }

    @Transactional(readOnly = true)
    public boolean isSaved(Long postId, User currentUser) {
        Post post = postRepository.findById(postId).orElseThrow(()-> new EntityNotFoundException("post not found"));
        return savePostsRepository.existsByUserAndPost(currentUser, post);
    }

    @Transactional(readOnly = true)
    public List<Post> getSavedQuestions(User user){
        return savePostsRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(SavePosts::getPost)
                .toList();
    }

}
