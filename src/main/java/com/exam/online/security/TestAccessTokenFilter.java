package com.exam.online.security;

import com.exam.online.entity.TestInvitation;
import com.exam.online.service.TestInvitationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class TestAccessTokenFilter extends OncePerRequestFilter {
    
    private final TestInvitationService invitationService;
    
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        
        String path = request.getRequestURI();
        
        // Check if this is a test access request
        if (path.startsWith("/exam/access/") || path.startsWith("/api/exam/start/")) {
            String token = extractToken(path);
            
            if (token != null) {
                try {
                    TestInvitation invitation = invitationService.validateAccessToken(token);
                    
                    // Store invitation in request attribute for later use
                    request.setAttribute("testInvitation", invitation);
                    request.setAttribute("examId", invitation.getExam().getExamId());
                    request.setAttribute("candidateEmail", invitation.getCandidateEmail());
                    
                    log.info("Valid test access token for exam: {} by: {}", 
                        invitation.getExam().getExamId(), 
                        invitation.getCandidateEmail());
                    
                } catch (Exception e) {
                    log.error("Invalid test access token: {}", e.getMessage());
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write(
                        "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}"
                    );
                    return;
                }
            }
        }
        
        filterChain.doFilter(request, response);
    }
    
    private String extractToken(String path) {
        if (path.startsWith("/exam/access/")) {
            return path.substring("/exam/access/".length());
        } else if (path.startsWith("/api/exam/start/")) {
            return path.substring("/api/exam/start/".length());
        }
        return null;
    }
}
