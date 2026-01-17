package com.stackoverflow.clone.controller;

import com.stackoverflow.clone.dto.EmailVerification;
import com.stackoverflow.clone.dto.SignUpDto;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.service.impl.AuthtenticationService;
import com.stackoverflow.clone.service.impl.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthtenticationService authtenticationService;
    private final EmailService emailService;

    @Autowired
    public AuthController(AuthtenticationService authtenticationService,
                          EmailService emailService) {
        this.authtenticationService = authtenticationService;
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
        authtenticationService.createUser(signUpDto);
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