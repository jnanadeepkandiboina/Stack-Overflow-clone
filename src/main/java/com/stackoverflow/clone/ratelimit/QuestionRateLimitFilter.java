package com.stackoverflow.clone.ratelimit;

import com.stackoverflow.clone.entity.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class QuestionRateLimitFilter extends OncePerRequestFilter {

    private final RedisRateLimitService rateLimitService;

    public QuestionRateLimitFilter(RedisRateLimitService rateLimitService) {
        this.rateLimitService = rateLimitService;
    }

    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
        throws ServletException, IOException {

        if(isAskQuestionRequest(request)) {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if(authentication != null && authentication.isAuthenticated() &&
            !(authentication instanceof AnonymousAuthenticationToken)){
                String username = ((UserDetails) authentication.getPrincipal())
                        .getUsername();

                if (!rateLimitService.isAllowed(username)) {
                    response.setStatus(429);
                    response.setContentType("text/plain");
                    response.getWriter().write(
                            "Rate limit exceeded: 2 questions per hour allowed."
                    );
                    return;
                }
            }
        }
        filterChain.doFilter(request, response);
    }

    private boolean isAskQuestionRequest(HttpServletRequest request){
        return "POST".equalsIgnoreCase(request.getMethod()) && request.getRequestURI().equals("/post/create");
    }
}
