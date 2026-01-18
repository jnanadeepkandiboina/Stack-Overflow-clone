package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.dto.ProfileActivityDto;
import com.stackoverflow.clone.dto.UserProfileDto;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.entity.UserBadge;
import com.stackoverflow.clone.service.PostService;
import com.stackoverflow.clone.service.ProfileService;
import com.stackoverflow.clone.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;

@Controller
@AllArgsConstructor
@RequestMapping("/profile")
public class ProfileController {
    private final ProfileService profileService;

    @GetMapping
    public String profile(@RequestParam(required = false, defaultValue = "profile") String tab, Model model) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            return "redirect:/login";
        }

        String email = authentication.getName();

        UserProfileDto profile = profileService.getProfile(email);

        String lastSeenLabel = resolveLastSeen(profile.getUser().getLastSeenAt());

        model.addAttribute("profile", profile);
        model.addAttribute("lastSeenLabel", lastSeenLabel);
        model.addAttribute("activeTab", tab);

        return "profile/user-profile";
    }

    private String resolveLastSeen(LocalDateTime lastSeen) {

        if (lastSeen == null) {
            return "never";
        }

        if (lastSeen.isAfter(LocalDateTime.now().minusDays(1))) {
            return "today";
        }

        if (lastSeen.isAfter(LocalDateTime.now().minusDays(7))) {
            return "this week";
        }

        return "earlier";
    }

    @GetMapping("/profile/activity")
    public String activity(
            @RequestParam(defaultValue = "summary") String tab,
            Model model) {

//        ProfileActivityDto activity =
//                profileService.getActivity(tab);

        model.addAttribute("tab", tab);
//        model.addAttribute("activity", activity);
        return "profile/activity";
    }

}
