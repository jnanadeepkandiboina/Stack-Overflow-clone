package com.stackoverflow.clone.service.impl;

import com.stackoverflow.clone.dto.EmailVerification;
import com.stackoverflow.clone.dto.SignUpDto;
import com.stackoverflow.clone.entity.PendingUser;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.repository.PendingUserRepository;
import com.stackoverflow.clone.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
public class AuthtenticationService {

    private final PendingUserRepository pendingUserRepository;
    private final EmailService emailService;

    @Autowired
    public AuthtenticationService(PendingUserRepository pendingUserRepository,
                                  EmailService emailService) {
        this.pendingUserRepository = pendingUserRepository;
        this.emailService = emailService;
    }

    public void createUser(SignUpDto signUpDto) {
        String otp = String.valueOf(new Random().nextInt(900000) + 100000);

        PendingUser pendingUser;
        if(pendingUserRepository.findByEmail(signUpDto.getEmail()) == null){
            pendingUser = new PendingUser();
        }
        else{
            pendingUser = pendingUserRepository.findByEmail(signUpDto.getEmail());
        }

        pendingUser.setName(signUpDto.getName());
        pendingUser.setEmail(signUpDto.getEmail());
        pendingUser.setPassword("{noop}" + signUpDto.getPassword());
        pendingUser.setOtp(otp);
        pendingUser.setExpiryTime(LocalDateTime.now().plusMinutes(10));

        pendingUserRepository.save(pendingUser);
        emailService.sendOtp(signUpDto.getEmail(), otp);
    }
}
