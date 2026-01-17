package com.stackoverflow.clone.service;

import com.stackoverflow.clone.dto.QuestionResponseDto;

import java.util.List;

public interface FilterQuestionService {
    List<QuestionResponseDto> getQuestionsByDate();

    List<QuestionResponseDto> getActiveQuestions();

    List<QuestionResponseDto> getUnansweredQuestions();

    List<QuestionResponseDto> getQuestionsByScore();

    List<QuestionResponseDto> getQuestionsByFilter(String filter);

}
