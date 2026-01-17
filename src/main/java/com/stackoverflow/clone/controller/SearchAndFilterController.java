package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.dto.QuestionResponseDto;
import com.stackoverflow.clone.service.FilterQuestionService;
import com.stackoverflow.clone.service.PostService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@AllArgsConstructor
@RequestMapping("/questions")
public class SearchAndFilterController {
    private final PostService postService;
    private final FilterQuestionService filterQuestionService;

    @RequestMapping("/search")
    public String processSearch(@RequestParam(name = "q", required = false) String query,
                                Model model) {
        if(query == null || query.trim().isEmpty()) {
            return "redirect:/";
        }

        List<QuestionResponseDto> results = postService.searchQuestions(query);

        model.addAttribute("listOfQuestions", results);
        model.addAttribute("searchQuery", query);
        model.addAttribute("pageTitle", "Search Results for '" + query + "'");

        return "home/questions";
    }

    @RequestMapping({"", "/", "/{tab}"})
    public String showQuestions(@PathVariable(required = false) String tab, Model model) {
        String activeTab = (tab == null || tab.trim().isEmpty()) ? "newest" : tab.toLowerCase();

        List<QuestionResponseDto> questions = filterQuestionService.getQuestionsByFilter(activeTab);

        model.addAttribute("listOfQuestions", questions);
        model.addAttribute("activeTab", activeTab);

        return "home/questions";
    }
}
