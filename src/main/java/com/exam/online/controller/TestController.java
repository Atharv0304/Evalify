package com.exam.online.controller;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
@CrossOrigin(origins = "*")
public class TestController {

    @PostMapping("/batch-debug")
    public Map<String, Object> debugBatch(@RequestBody Map<String, Object> rawBody) {
        System.out.println("========== RAW REQUEST DEBUG ==========");
        System.out.println("Raw Body: " + rawBody);
        System.out.println("batchName: " + rawBody.get("batchName"));
        System.out.println("batchPassword: " + rawBody.get("batchPassword"));
        System.out.println("description: " + rawBody.get("description"));
        System.out.println("studentEmails: " + rawBody.get("studentEmails"));
        System.out.println("======================================");
        return Map.of(
            "received", rawBody,
            "batchPasswordPresent", rawBody.containsKey("batchPassword"),
            "batchPasswordValue", rawBody.get("batchPassword"),
            "batchPasswordLength", rawBody.get("batchPassword") != null ? rawBody.get("batchPassword").toString().length() : 0
        );
    }
}
