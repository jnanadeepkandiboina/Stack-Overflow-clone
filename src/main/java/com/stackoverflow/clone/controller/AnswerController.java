package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.dto.AcceptAnswerResponseDto;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.service.PostService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@Controller
@AllArgsConstructor
@RequestMapping("/answer")
public class AnswerController {
    private PostService postService;

    @PostMapping("/delete/{id}")
    public String deleteAnswer(@PathVariable Long id, @RequestParam Long questionId) {
        postService.deleteById(id);

        return "redirect:/post/view/" + questionId;
    }

    @PostMapping("/saveOrUpdate")
    public String saveOrUpdateAnswer(@RequestParam(required = false) Long id,
                                     @RequestParam Long questionId,
                                     @RequestParam String body,
                                     Principal principal) {
        if (id == null || id == 0) {
            String userEmail = principal.getName();
            postService.saveAnswer(questionId, body, userEmail);
        } else {
            postService.updateAnswer(id, body);
        }

        return "redirect:/post/view/" + questionId;
    }


    @PostMapping("/accept/{answerId}")
    public ResponseEntity<AcceptAnswerResponseDto> acceptAnswer(@PathVariable Long answerId, Principal principal) {
        int newReputation = postService.acceptAnswer(answerId, principal.getName());

        return ResponseEntity.ok(new AcceptAnswerResponseDto("Success", newReputation));
    }
}
