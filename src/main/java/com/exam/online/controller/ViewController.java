package com.exam.online.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ViewController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "role-selection";
    }

    @GetMapping("/register-student")
    public String registerStudent() {
        return "register-new";
    }

    @GetMapping("/register-creator")
    public String registerCreator() {
        return "register-creator";
    }

    @GetMapping("/exams")
    public String exams() {
        return "exams";
    }

    @GetMapping("/student/dashboard")
    public String studentDashboard() {
        return "student-dashboard";
    }

    @GetMapping("/my-results")
    public String myResults() {
        return "my-results";
    }

    @GetMapping("/practice")
    public String practice() {
        return "practice-home";
    }

    @GetMapping("/practice/programming/language-selection")
    public String practiceLanguageSelection() {
        return "practice-language-selection";
    }

    @GetMapping("/practice/programming/topic-selection")
    public String practiceTopicSelection() {
        return "practice-topic-selection";
    }

    @GetMapping("/practice/programming/difficulty-selection")
    public String practiceDifficultySelection() {
        return "practice-difficulty-selection";
    }

    @GetMapping("/practice/programming/question-count")
    public String practiceQuestionCount() {
        return "practice-question-count";
    }

    @GetMapping("/practice/question/{index}")
    public String practiceQuestion() {
        return "practice-question";
    }

    @GetMapping("/practice/summary")
    public String practiceSummary() {
        return "practice-summary";
    }

    @GetMapping("/practice-dashboard")
    public String practiceDashboard() {
        return "practice-dashboard";
    }

    @GetMapping("/subscribe")
    public String subscribe() {
        return "subscribe";
    }

    @GetMapping("/verify-email")
    public String verifyEmail() {
        return "verify-email";
    }
}
