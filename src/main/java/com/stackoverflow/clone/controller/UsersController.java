package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.dto.UserPublicProfileDto;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.service.SavePostService;
import com.stackoverflow.clone.service.UserService;
import com.stackoverflow.clone.service.impl.AuthenticationService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@AllArgsConstructor
@RequestMapping("/users")
public class UsersController {

    private final UserService userService;
    private final AuthenticationService authService;
    private final SavePostService savePostService;

    @GetMapping
    public String usersList(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "profile/users";
    }

    @GetMapping("/{id}")
    public String userProfile(
            @PathVariable Long id,
            @RequestParam(defaultValue = "profile") String tab,
            Model model
    ) {

        UserPublicProfileDto profile = userService.getPublicProfile(id);

        User currentUser = authService.getCurrentUser().orElse(null);
        boolean isSelf = currentUser != null && currentUser.getId().equals(id);

        if (isSelf) {
            model.addAttribute("savedQuestions",
                    savePostService.getSavedQuestions(currentUser));
        }

        model.addAttribute("profile", profile);
        model.addAttribute("activeTab", tab);
        model.addAttribute("isSelf", isSelf);

        return "profile/user-profile-public";
    }
}

