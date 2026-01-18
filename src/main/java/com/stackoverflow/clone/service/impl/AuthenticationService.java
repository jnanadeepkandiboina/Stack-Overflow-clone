package com.stackoverflow.clone.service.impl;

import com.stackoverflow.clone.dto.SignUpDto;
import com.stackoverflow.clone.entity.User;
import com.stackoverflow.clone.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AuthenticationService {

    private final UserRepository userRepository;

    @Autowired
    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void createUser(SignUpDto signUpDto) {
        User user = new User();
        user.setName(signUpDto.getName());
        user.setEmail(signUpDto.getEmail());
        user.setPassword("{noop}" + signUpDto.getPassword());
        user.setRole("ROLE_AUTHOR");
        user.setLastSeenAt(LocalDateTime.now());
        user.setEnabled(true);

        userRepository.save(user);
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
