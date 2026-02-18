package com.exam.onlineexam.entity;

import jakarta.persistence.*;

@Entity
public class Exam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    private int duration; // minutes

    private int totalMarks;

    @Enumerated(EnumType.STRING)
    private ExamType examType;

    private boolean active = true;

    // getters & setters
}
