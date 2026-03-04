package com.exam.onlineexam.controller;

import com.exam.onlineexam.entity.Role;
import com.exam.onlineexam.entity.User;
import com.exam.onlineexam.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @PostMapping("/do-register")
    public String doRegister(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam Role role,
            Model model) {

        if (userRepository.findByEmail(email).isPresent()) {
            model.addAttribute("error", "Email already exists");
            return "register";
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);

        if (role == Role.COMPANY) {
            user.setEnabled(false); // needs admin approval
        } else {
            user.setEnabled(true);
        }

        userRepository.save(user);

        model.addAttribute(
                "success",
                role == Role.COMPANY
                        ? "Registration successful! Wait for admin approval."
                        : "Registration successful! Please login."
        );

        return "login";
    }
}
