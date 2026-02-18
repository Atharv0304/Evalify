package com.exam.online.controller;

import com.exam.online.dto.*;
import com.exam.online.service.CreatorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/api/creator")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CreatorController {

    private final CreatorService creatorService;

    @PostMapping("/register")
    @ResponseBody
    public ResponseEntity<?> registerCreator(@RequestBody CreatorRegistrationRequest request) {
        try {
            VerificationResponse response = creatorService.registerCreator(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    VerificationResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .build()
            );
        }
    }

    @GetMapping("/verify")
    public String verifyEmail(@RequestParam("token") String token) {
        try {
            VerificationResponse response = creatorService.verifyEmail(token);
            return "redirect:/login?verified=true";
        } catch (RuntimeException e) {
            return "redirect:/login?verified=false&error=" + e.getMessage();
        }
    }

    @PostMapping("/login")
    @ResponseBody
    public ResponseEntity<?> login(@RequestBody CreatorLoginRequest request) {
        try {
            CreatorResponse response = creatorService.login(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    VerificationResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .build()
            );
        }
    }
}
