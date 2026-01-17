package com.stackoverflow.clone.service.impl;

import com.stackoverflow.clone.entity.PendingUser;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.repository.PendingUserRepository;
import com.stackoverflow.clone.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EmailService {
    @Autowired
    private JavaMailSender javaMailSender;
    private PendingUserRepository pendingUserRepository;
    private UserRepository userRepository;

    public EmailService(JavaMailSender javaMailSender,
                        PendingUserRepository pendingUserRepository,
                        UserRepository userRepository){
        this.javaMailSender = javaMailSender;
        this.pendingUserRepository = pendingUserRepository;
        this.userRepository = userRepository;
    }

    public void sendOtp(String email, String otp){
        SimpleMailMessage simpleMailMessage = new SimpleMailMessage();
        simpleMailMessage.setTo(email);
        simpleMailMessage.setSubject("Verify your email");
        simpleMailMessage.setText("Your OTP is " + otp + "\nValid for 10 minutes");

        javaMailSender.send(simpleMailMessage);
    }

    public boolean verifyOtp(String email, String otp){
        PendingUser pendingUser = pendingUserRepository.findByEmail(email);
        String userOtp = pendingUser.getOtp();

        if(pendingUser == null) {
            return false;
        }
        if(pendingUser.getExpiryTime().isBefore(LocalDateTime.now())) {
            return false;
        }
        if(!userOtp.equals(otp)){
            return false;
        }

        User user = new User();
        user.setName(pendingUser.getName());
        user.setEmail(pendingUser.getEmail());
        user.setPassword(pendingUser.getPassword());
        user.setRole("ROLE_AUTHOR");
        user.setLastSeenAt(LocalDateTime.now());
        userRepository.save(user);
        pendingUserRepository.delete(pendingUser);

        return true;
    }
}
