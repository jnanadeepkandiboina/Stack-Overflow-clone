package com.stackoverflow.clone.utils;

import com.stackoverflow.clone.dto.QuestionResponseDto;
import com.stackoverflow.clone.entity.Post;

public class PostUtilities {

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
}
