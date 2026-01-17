package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.dto.QuestionResponseDto;
import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.service.PostService;
import com.stackoverflow.clone.service.SavePostService;
import com.stackoverflow.clone.service.impl.AuthenticationService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@Controller
public class HomeController {
    private  PostService postService;
    private final AuthenticationService authenticationService;
    private final SavePostService savePostService;

    @GetMapping("/")
    public String home(Model model) {

        User user = authenticationService.getCurrentUser().orElse(null);

        List<QuestionResponseDto> questions = postService.getAllQuestions();

        if (user != null) {
            Set<Long> savedIds = savePostService.getSavedQuestions(user)
                    .stream()
                    .map(Post::getId)
                    .collect(Collectors.toSet());

            questions.forEach(q ->
                    q.setSaved(savedIds.contains(q.getId()))
            );

            model.addAttribute("savedQuestions",
                    savePostService.getSavedQuestions(user));
        }

        model.addAttribute("listOfQuestions", questions);
        return "home/home-page";
    }
}
