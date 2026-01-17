package com.stackoverflow.clone.dto;


import com.stackoverflow.clone.entity.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class EmailVerification {
    private String otp;
    private LocalDateTime expiryTime;
    private String email;
}
