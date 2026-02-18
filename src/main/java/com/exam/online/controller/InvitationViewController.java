package com.exam.online.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class InvitationViewController {
    
    @GetMapping("/admin/send-invitations")
    public String sendInvitationsPage() {
        return "send-invitations";
    }
    
    @GetMapping("/admin/view-invitations")
    public String viewInvitationsPage() {
        return "view-invitations";
    }
    
    @GetMapping("/exam/access/{token}")
    public String examAccessPage(@PathVariable String token) {
        return "exam-access";
    }
}
