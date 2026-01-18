package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.dto.SignUpDto;
import com.stackoverflow.clone.service.impl.AuthenticationService;
import com.stackoverflow.clone.service.impl.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationService authenticationService;
    private final EmailService emailService;

    @Autowired
    public AuthController(AuthenticationService authenticationService,
                          EmailService emailService) {
        this.authenticationService = authenticationService;
        this.emailService = emailService;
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

    @PostMapping("/verify-otp")
    public String signup(@ModelAttribute("signup") SignUpDto signUpDto, Model model) {
        authenticationService.createUser(signUpDto);
        model.addAttribute("email" , signUpDto.getEmail());
        return "security/verify-otp";
    }

    @PostMapping("/createuser")
    public String verifyotp(@RequestParam String otp,
                            @RequestParam String email,
                            Model model){
        Boolean verifyOtp = emailService.verifyOtp(email, otp);

        if(verifyOtp){
            System.out.println("OTP is right");
            return "security/login";
        }
        else{
            System.out.println("OTP is not right");
            model.addAttribute("otp", otp);
            model.addAttribute("error", "Invalid OTP");
            model.addAttribute("email" , email);
            return "security/verify-otp";
        }
    }
}