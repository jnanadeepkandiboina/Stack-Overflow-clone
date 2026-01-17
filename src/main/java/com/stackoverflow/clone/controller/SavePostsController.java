package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.entity.Post;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.service.SavePostService;
import com.stackoverflow.clone.service.impl.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping
public class SavePostsController {
    private final SavePostService savePostService;
    private final AuthenticationService authenticationService;

//    @PostMapping("/questions/{id}/save")
//    public String toggleSave(@PathVariable Long id,
//                             RedirectAttributes redirectAttributes){
//
//        User user = authenticationService.getCurrentUser()
//                .orElseThrow(() -> new IllegalStateException("Login required"));
//
//        boolean saved = savePostService.toggleSave(id, user);
//
//        redirectAttributes.addFlashAttribute(
//                "message",
//                saved ? "Question saved" : "Question unsaved"
//        );
//
//        return "redirect:/post/view/" + id;
//    }

    @GetMapping("/users/me/saved")
    public String viewSavedQuestions(Model model) {

        User user = authenticationService.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException("Login required"));

        List<Post> savedQuestions = savePostService.getSavedQuestions(user);
        model.addAttribute("savedQuestions", savedQuestions);

        return "saved-questions";
    }

    @PostMapping("/api/posts/{postId}/save-toggle")
    @ResponseBody
    public Map<String, Boolean> toggleSaveAjax(@PathVariable Long postId) {

        User currentUser = authenticationService.getCurrentUser()
                .orElseThrow(() -> new IllegalStateException("Login required"));

        boolean saved = savePostService.toggleSave(postId, currentUser);

        return Map.of("saved", saved);
    }
}
