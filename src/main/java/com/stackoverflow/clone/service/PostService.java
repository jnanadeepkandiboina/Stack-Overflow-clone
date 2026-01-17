package com.stackoverflow.clone.service;

import com.stackoverflow.clone.dto.QuestionRequestDto;
import com.stackoverflow.clone.dto.QuestionResponseDto;
import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.User;

import java.util.List;
import java.util.Optional;

public interface PostService {
    void createQuestion(QuestionRequestDto question, String userEmail);

    List<QuestionResponseDto> getAllQuestions();

    QuestionResponseDto getQuestionById(Long id, String userEmail);

    void deleteQuestionById(Long id);

    QuestionResponseDto updateQuestion(QuestionRequestDto questionRequestDto);

    void saveAnswer(Long questionId, String body, String userEmail);

    List<Post> getAnswersByQuestionId(Long questionId);

    void closeQuestion(Long id);

    List<QuestionResponseDto> searchQuestions(String query);

    void deleteById(Long id);

    Optional<Post> findById(Long id);

    void updateAnswer(Long id, String body);

    int acceptAnswer(Long answerId, String userEmail);

    User hardCodedUser();

    Post getAnswerById(Long id);

    public boolean isDuplicateQuestion(QuestionRequestDto questionRequestDto);
}
