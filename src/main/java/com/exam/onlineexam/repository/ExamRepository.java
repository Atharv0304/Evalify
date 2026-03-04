package com.exam.onlineexam.controller;

import com.exam.onlineexam.entity.Exam;
import com.exam.onlineexam.entity.ExamType;
import com.exam.onlineexam.entity.Role;
import com.exam.onlineexam.entity.User;
import com.exam.onlineexam.repository.ExamRepository;
import com.exam.onlineexam.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExamRepository examRepository;

    // =========================
    // ADMIN DASHBOARD
    // =========================
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {

        // Pending company approvals
        List<User> pendingCompanies =
                userRepository.findByRoleAndEnabled(Role.COMPANY, false);

        // All exams (optional but useful)
        List<Exam> exams = examRepository.findAll();

        model.addAttribute("companies", pendingCompanies);
        model.addAttribute("exams", exams);

        return "admin-dashboard";
    }

    // =========================
    // APPROVE COMPANY
    // =========================
    @GetMapping("/approve/{id}")
    public String approveCompany(@PathVariable Long id) {

        User company = userRepository.findById(id).orElse(null);

        if (company != null && company.getRole() == Role.COMPANY) {
            company.setEnabled(true);
            userRepository.save(company);
        }

        return "redirect:/admin/dashboard";
    }

    // =========================
    // CREATE EXAM (FORM)
    // =========================
    @GetMapping("/exam/create")
    public String createExamForm(Model model) {

        model.addAttribute("exam", new Exam());
        model.addAttribute("types", ExamType.values());

        return "create-exam";
    }

    // =========================
    // SAVE EXAM
    // =========================
    @PostMapping("/exam/save")
    public String saveExam(@ModelAttribute Exam exam) {

        examRepository.save(exam);

        return "redirect:/admin/dashboard";
    }
}
