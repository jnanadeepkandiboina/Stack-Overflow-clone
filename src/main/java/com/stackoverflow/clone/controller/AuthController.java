package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.dto.SignUpDto;
import com.stackoverflow.clone.service.impl.AuthenticationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    @Autowired
    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "security/login";
    }

    @GetMapping("/signup")
    public String showSignupPage(Model model) {
        model.addAttribute("signup", new SignUpDto());
        return "security/sign-up";
    }

    @PostMapping("/createuser")
    public String signup(@ModelAttribute("signup") SignUpDto signUpDto) {
        authenticationService.createUser(signUpDto);
        return "redirect:/auth/login";
    }
}
