package com.stackoverflow.clone.service.impl;

import com.stackoverflow.clone.dto.SignUpDto;
import com.stackoverflow.clone.entity.PendingUser;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.repository.PendingUserRepository;
import com.stackoverflow.clone.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class AuthenticationService {

    private final PendingUserRepository pendingUserRepository;
    private final EmailService emailService;
    private final UserRepository userRepository;


    @Autowired
    public AuthenticationService(PendingUserRepository pendingUserRepository,
                                 EmailService emailService, UserRepository userRepository) {
        this.pendingUserRepository = pendingUserRepository;
        this.emailService = emailService;
        this.userRepository = userRepository;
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

    public Optional<User> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()
                || auth.getPrincipal().equals("anonymousUser")) {
            return Optional.empty();
        }

        String email = auth.getPrincipal() instanceof UserDetails
                ? ((UserDetails) auth.getPrincipal()).getUsername()
                : auth.getPrincipal().toString();

        return userRepository.findByEmail(email);
    }
}
