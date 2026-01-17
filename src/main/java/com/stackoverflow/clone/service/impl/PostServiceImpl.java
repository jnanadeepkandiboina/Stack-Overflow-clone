package com.stackoverflow.clone.service.impl;

import com.stackoverflow.clone.dto.AnswerResponseDto;
import com.stackoverflow.clone.dto.QuestionRequestDto;
import com.stackoverflow.clone.dto.QuestionResponseDto;
import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.PostVote;
import com.stackoverflow.clone.entity.Tag;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.enums.PostStatus;
import com.stackoverflow.clone.enums.PostType;
import com.stackoverflow.clone.repository.*;
import com.stackoverflow.clone.service.CommentService;
import com.stackoverflow.clone.service.PostService;
import com.stackoverflow.clone.service.UserService;
import com.stackoverflow.clone.utils.TagUtilities;
import com.stackoverflow.clone.utils.TimeUtilities;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.apache.commons.text.similarity.LevenshteinDistance;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@AllArgsConstructor
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostVoteRepository postVoteRepository;
    private final CommentRepository commentRepository;
    private final CommentService commentService;
    private final TagUtilities tagUtilities;
    private final UserService userService;

    @Transactional
    @Override
    public void createQuestion(QuestionRequestDto question, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        Post post = new Post();

        post.setParent(null);
        post.setPostType(PostType.QUESTION);
        post.setTitle(question.getTitle());
        post.setBody(question.getBody());
        post.setAuthor(user);
        post.setScore(0);
        post.setViewCount(0);
        post.setAcceptedAnswer(false);
        post.setPostStatus(PostStatus.ACTIVE);

        Set<Tag> tagEntities = tagUtilities.parseTagNames(question.getTags());
        post.setTags(tagEntities);

        postRepository.save(post);
    }

    public List<QuestionResponseDto> getAllQuestions() {
        List<Post> questionPosts = postRepository.findAllByPostType(PostType.QUESTION);
        List<QuestionResponseDto> questionResponseDtos = new ArrayList<>();

        for (Post post : questionPosts) {
            questionResponseDtos.add(toQuestionResponseDTO(post));
        }

        return questionResponseDtos;
    }

    @Override
    @Transactional
    public QuestionResponseDto getQuestionById(Long id, String userEmail) {
        Post question = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        QuestionResponseDto dto = toQuestionResponseDTO(question);

        if (userEmail != null) {
            Optional<User> currentUserOpt = userRepository.findByEmail(userEmail);
            if (currentUserOpt.isPresent()) {
                User currentUser = currentUserOpt.get();

                Optional<PostVote> vote = postVoteRepository
                        .findByUserIdAndPostId(currentUser.getId(), question.getId());
                vote.ifPresent(postVote -> dto.setUserVote(postVote.getType().toString()));
            }
        }

        List<Post> answers = postRepository
                .findByParentIdAndPostTypeOrderByCreatedAtDesc(id, PostType.ANSWER);
        List<AnswerResponseDto> answerDtos = new ArrayList<>();

        for (Post a : answers) {
            AnswerResponseDto answerResponseDto = toAnswerDto(a);

            if (userEmail != null) {
                Optional<User> currentUserOpt = userRepository.findByEmail(userEmail);
                if (currentUserOpt.isPresent()) {
                    User currentUser = currentUserOpt.get();

                    Optional<PostVote> answerVote = postVoteRepository
                            .findByUserIdAndPostId(currentUser.getId(), a.getId());

                    answerVote.ifPresent(ansVote ->
                            answerResponseDto.setUserVote(ansVote.getType().toString())
                    );
                }
            }
            answerDtos.add(answerResponseDto);
        }
        dto.setAnswers(answerDtos);
        dto.setAnswersCount(answerDtos.size());

        return dto;
    }

    @Transactional
    public void updateAnswer(Long id, String body){
        Post answer = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Answer not found"));
        answer.setBody(body);
    }

    @Override
    @Transactional
    public int acceptAnswer(Long answerId, String userEmail) {
        Post answer = postRepository.findById(answerId)
                .orElseThrow(() -> new RuntimeException("Answer not found"));
        Post question = answer.getParent();
        User currentUser = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!question.getAuthor().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Only the question author can accept an answer");
        }

        if (answer.isAcceptedAnswer()) {
            answer.setAcceptedAnswer(false);
            postRepository.save(answer);

            userService.recalculateReputation(answer.getAuthor().getId());
            userService.updateReputation(currentUser, -2);

        } else {
            List<Post> allAnswers = postRepository.findByParentIdAndPostTypeOrderByCreatedAtDesc(
                    question.getId(), PostType.ANSWER
            );

            for (Post otherAnswer : allAnswers) {
                if (otherAnswer.isAcceptedAnswer()) {
                    otherAnswer.setAcceptedAnswer(false);
                    postRepository.save(otherAnswer);

                    userService.recalculateReputation(otherAnswer.getAuthor().getId());
                }
            }

            answer.setAcceptedAnswer(true);
            postRepository.save(answer);

            userService.recalculateReputation(answer.getAuthor().getId());
            userService.updateReputation(currentUser, 2);
        }

        User refreshedUser = userRepository.findById(answer.getAuthor().getId()).orElseThrow();
        return refreshedUser.getReputation();
    }

    public List<Post> getAnswersByQuestionId(Long questionId) {
        return postRepository.findByParentIdAndPostTypeOrderByCreatedAtDesc(
                questionId,
                PostType.ANSWER
        );
    }

    @Override
    public Post getAnswerById(Long id) {
        Post answer = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Answer not found"));

        if(answer.getPostType() != PostType.ANSWER){
            throw new RuntimeException("Given post is not an Answer");
        }

        return answer;
    }

    @Override
    @Transactional
    public void closeQuestion(Long id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if(post.getPostStatus() == PostStatus.ACTIVE) {
            post.setPostStatus(PostStatus.CLOSED);
        }
        else {
            post.setPostStatus(PostStatus.ACTIVE);
        }

        postRepository.save(post);
    }

    @Override
    public List<QuestionResponseDto> searchQuestions(String query) {
        List<Post> results;

        if(query.startsWith("[") && query.endsWith("]")) {
            String tagName = query.substring(1, query.length() - 1);
            results = postRepository.searchByTag(tagName);
        }
        else {
            results = postRepository.searchByKeyword(query);
        }

        List<QuestionResponseDto> dtos = new ArrayList<>();
        for(Post post : results) {
            dtos.add(toQuestionResponseDTO(post));
        }

        return dtos;
    }

    @Transactional
    public void deleteById(Long id) {

        Post post = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found with id: " + id));

        // ✅ DELETE COMMENTS BY POST ID (CRITICAL)
        commentRepository.deleteByPostId(id);

        // ✅ DELETE VOTES
        postVoteRepository.deleteByPostId(id);

        // ✅ DELETE POST (entity delete, not deleteById)
        postRepository.delete(post);
    }


    @Override
    public Optional<Post> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public QuestionResponseDto updateQuestion(QuestionRequestDto questionRequestDto) {
        Post question = postRepository.findById(questionRequestDto.getId())
                .orElseThrow(() -> new RuntimeException("Question not found"));

        question.setTitle(questionRequestDto.getTitle());
        question.setBody(questionRequestDto.getBody());

        Set<Tag> tagEntities = tagUtilities.parseTagNames(questionRequestDto.getTags());
        question.setTags(tagEntities);

        postRepository.save(question);

        return toQuestionResponseDTO(question);
    }

    @Transactional
    @Override
    public void saveAnswer(Long questionId, String body, String userEmail) {
        Post question = postRepository.findById(questionId)
                .orElseThrow(() -> new RuntimeException("Question not found"));
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Post answer = new Post();
        answer.setBody(body);
        answer.setPostType(PostType.ANSWER);
        answer.setParent(question);
        answer.setAuthor(user);
        answer.setPostStatus(PostStatus.ACTIVE);

        postRepository.save(answer);
    }

    public User hardCodedUser(){
        User user = userRepository.findByEmail("tom@gmail.com")
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user;
    }

    @Transactional
    public void deleteQuestionById(Long id) {

        // 1️⃣ Load question WITH answers
        Post question = postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));

        // 2️⃣ Collect question + answer IDs
        List<Long> postIds = new ArrayList<>();
        postIds.add(id);

        if (question.getAnswers() != null) {
            for (Post answer : question.getAnswers()) {
                postIds.add(answer.getId());
            }
        }

        // 3️⃣ DELETE COMMENTS (FK → posts)
        for (Long postId : postIds) {
            commentRepository.deleteByPostId(postId);
        }

        // 4️⃣ DELETE VOTES (FK → posts)
        postVoteRepository.deleteAllByPostIdIn(postIds);

        // 5️⃣ DELETE QUESTION (answers cascade)
        postRepository.delete(question);
    }



    @Transactional
    public void deleteAnswer(Long id) {
        postVoteRepository.deleteByPostId(id);
        postRepository.deleteById(id);
    }

    public QuestionResponseDto toQuestionResponseDTO(Post question) {
        QuestionResponseDto questionResponseDto = new QuestionResponseDto();
        TimeUtilities timeUtilities = new TimeUtilities();

        questionResponseDto.setId(question.getId());
        questionResponseDto.setTitle(question.getTitle());
        questionResponseDto.setExcerpt(question.getBody()
                .substring(0, Math.min(question.getBody().length(), 300)));
        questionResponseDto.setBody(question.getBody());
        questionResponseDto.setAskedAgo(timeUtilities.timeAgo(question.getCreatedAt()));
        questionResponseDto.setModifiedAgo(timeUtilities.timeAgo(question.getUpdatedAt()));
        questionResponseDto.setCreatedAt(question.getCreatedAt());
        questionResponseDto.setUpdatedAt(question.getUpdatedAt());

        questionResponseDto.setViewCount(question.getViewCount());
        questionResponseDto.setVoteCount(question.getScore());
        questionResponseDto.setAnswersCount(question.getAnswers().size());

        questionResponseDto.setAuthorId(question.getAuthor().getId());
        questionResponseDto.setAuthor(question.getAuthor());
        questionResponseDto.setAuthorReputation(question.getAuthor().getReputation());
        questionResponseDto.setTags(TagUtilities.extractTagNames(question.getTags()));
        questionResponseDto.setStatus(question.getPostStatus().toString());

        boolean accepted = question.getAnswers().stream()
                .anyMatch(Post::isAcceptedAnswer);
        questionResponseDto.setHasAcceptedAnswer(accepted);

        return questionResponseDto;
    }

    private AnswerResponseDto toAnswerDto(Post answer) {
        AnswerResponseDto dto = new AnswerResponseDto();

        dto.setId(answer.getId());
        dto.setBody(answer.getBody());
        dto.setVoteCount(answer.getScore());
        dto.setCreatedAt(answer.getCreatedAt());
        dto.setAcceptedAnswer(answer.isAcceptedAnswer());
        dto.setComments(commentService.getCommentsByPostId(answer.getId(), "test@test.com"));

        if (answer.getAuthor() != null) {
            dto.setAuthor(answer.getAuthor());
        }

        return dto;
    }

    public boolean isDuplicateQuestion(QuestionRequestDto questionRequestDto){
        List<Post> allPosts = postRepository.findAll();
        String newTitle = questionRequestDto.getTitle().toLowerCase().trim();
        String newBodyContent = questionRequestDto.getBody().toLowerCase().trim();

        LevenshteinDistance ld = new LevenshteinDistance();

        for (Post post : allPosts) {
            String existingTitle = post.getTitle();

            if(existingTitle != null){
                existingTitle.toLowerCase().trim();
                int distance = ld.apply(newTitle, existingTitle);
                int maxLength = Math.max(newTitle.length(), existingTitle.length());
                double similarity = 1.0 - ((double) distance / maxLength);

                if (similarity > 0.85) {
                    return true;
                }
            }
        }

        for(Post post : allPosts){
            String existingBody = post.getBody().toLowerCase().trim();

            int distance = ld.apply(newBodyContent, existingBody);
            int maxLength = Math.max(newBodyContent.length(), existingBody.length());
            double similarity = 1.0 - ((double) distance / maxLength);

            if (similarity > 0.85) {
                return true;
            }
        }

        return false;
    }
}
