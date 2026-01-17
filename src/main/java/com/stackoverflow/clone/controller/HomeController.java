package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.service.PostService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@AllArgsConstructor
@Controller
public class HomeController {
    private  PostService postService;

    @RequestMapping("/")
    public String showHomePage(Model model){
        model.addAttribute("listOfQuestions", postService.getAllQuestions());

        return "home/home-page";
    }
}
