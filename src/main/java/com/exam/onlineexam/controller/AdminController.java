package com.exam.onlineexam.controller;

import com.exam.onlineexam.entity.Role;
import com.exam.onlineexam.entity.User;
import com.exam.onlineexam.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class AdminController {
	@GetMapping("/exam/{id}/questions")
	public String addQuestionForm(@PathVariable Long id, Model model) {

	    Exam exam = examRepository.findById(id).orElse(null);

	    model.addAttribute("exam", exam);
	    model.addAttribute("question", new Question());

	    return "add-question";
	}

	@PostMapping("/exam/{id}/questions/save")
	public String saveQuestion(@PathVariable Long id,
	                           @ModelAttribute Question question) {

	    Exam exam = examRepository.findById(id).orElse(null);
	    question.setExam(exam);

	    questionRepository.save(question);

	    return "redirect:/admin/exam/" + id + "/questions";
	}

	

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Model model) {

        List<User> pendingCompanies =
                userRepository.findByRoleAndEnabled(Role.COMPANY, false);

        model.addAttribute("companies", pendingCompanies);
        return "admin-dashboard";
    }

    @GetMapping("/admin/approve/{id}")
    public String approveCompany(@PathVariable Long id) {

        User company = userRepository.findById(id).orElse(null);

        if (company != null) {
            company.setEnabled(true);
            userRepository.save(company);
        }

        return "redirect:/admin/dashboard";
    }
}
