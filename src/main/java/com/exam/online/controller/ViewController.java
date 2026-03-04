package com.exam.online.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ViewController {

    @GetMapping("/")
    public String index() {
        return "landing";
    }

    @GetMapping("/login")
    public String login() {
        return "auth-login";
    }

    @GetMapping("/register")
    public String register() {
        return "role-selection-new";
    }

    @GetMapping("/register/student")
    public String registerStudentNew() {
        return "auth-student-register";
    }

    @GetMapping("/register/creator")
    public String registerCreatorNew() {
        return "auth-creator-register";
    }

    @GetMapping("/auth/verify-email")
    public String verifyEmailPage() {
        return "auth-verify-otp";
    }

    @GetMapping("/exams")
    public String exams() {
        return "exams";
    }

    @GetMapping("/student/dashboard")
    public String studentDashboard() {
        return "student-dashboard-new";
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

    @GetMapping("/admin/dashboard")
    public String creatorDashboard() {
        return "creator-dashboard-new";
    }

    @GetMapping("/creator/dashboard")
    public String creatorDashboardNew() {
        return "creator-dashboard-new";
    }

    @GetMapping("/admin/create-exam")
    public String createExam() {
        return "create-exam";
    }

    @GetMapping("/creator/create-batch")
    public String createBatch() {
        return "creator-create-batch";
    }

    @GetMapping("/batch-delete-otp")
    public String batchDeleteOtp() {
        return "batch-delete-otp";
    }

    @GetMapping("/batch-join")
    public String batchJoin() {
        return "batch-join";
    }

    @GetMapping("/api/batch/join")
    public String batchJoinRedirect(@RequestParam Integer batchId) {
        return "redirect:/batch-join?batchId=" + batchId;
    }
}
