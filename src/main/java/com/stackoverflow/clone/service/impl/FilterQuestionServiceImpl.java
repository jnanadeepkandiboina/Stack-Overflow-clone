package com.stackoverflow.clone.service.impl;

import com.stackoverflow.clone.dto.QuestionResponseDto;
import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.enums.PostStatus;
import com.stackoverflow.clone.enums.PostType;
import com.stackoverflow.clone.repository.PostRepository;
import com.stackoverflow.clone.service.FilterQuestionService;
import com.stackoverflow.clone.utils.PostUtilities;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class FilterQuestionServiceImpl implements FilterQuestionService {
    private final PostRepository postRepository;

    @Override
    public List<QuestionResponseDto> getQuestionsByFilter(String filter) {
        if (filter == null || filter.trim().isEmpty()) {
            return getQuestionsByDate();
        }

        return switch (filter.toLowerCase()) {
            case "active" -> getActiveQuestions();
            case "unanswered" -> getUnansweredQuestions();
            case "score" -> getQuestionsByScore();
            case "week" -> getQuestionsByTimeFrame(7);
            case "month" -> getQuestionsByTimeFrame(30);
            default -> getQuestionsByDate();
        };
    }

    private List<QuestionResponseDto> getQuestionsByTimeFrame(int days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);

        List<Post> questions = postRepository
                .findByPostTypeAndCreatedAtAfter(PostType.QUESTION, startDate);

        return convertToDtoList(questions);
    }

    @Override
    public List<QuestionResponseDto> getQuestionsByDate() {
        List<Post> questions = postRepository.findByPostTypeOrderByCreatedAtDesc(PostType.QUESTION);
        return convertToDtoList(questions);
    }

    @Override
    public List<QuestionResponseDto> getActiveQuestions() {
        List<Post> questions = postRepository
                .findByPostStatusAndPostType(PostStatus.ACTIVE, PostType.QUESTION);
        return convertToDtoList(questions);
    }

    @Override
    public List<QuestionResponseDto> getUnansweredQuestions() {
        List<Post> questions = postRepository
                .findByPostTypeAndAnswersIsEmpty(PostType.QUESTION);
        return convertToDtoList(questions);
    }

    @Override
    public List<QuestionResponseDto> getQuestionsByScore() {
        List<Post> questions = postRepository.findByPostTypeOrderByScoreDesc(PostType.QUESTION);
        return convertToDtoList(questions);
    }

    private List<QuestionResponseDto> convertToDtoList(List<Post> posts) {
        List<QuestionResponseDto> dtos = new ArrayList<>();
        PostUtilities postUtilities = new PostUtilities();

        for (Post post : posts) {
            dtos.add(postUtilities.toQuestionResponseDTO(post));
        }
        return dtos;
    }
}