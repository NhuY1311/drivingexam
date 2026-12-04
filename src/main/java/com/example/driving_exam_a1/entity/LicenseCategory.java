package com.example.driving_exam_a1.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "license_categories")
public class LicenseCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 10)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "course_name", length = 150)
    private String courseName;

    @Column(name = "question_count", nullable = false)
    private int questionCount;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds;

    @Column(name = "pass_score", nullable = false)
    private int passScore;

    @Column(name = "description", length = 255)
    private String description;

    public LicenseCategory() {}

    public LicenseCategory(String code, String name, String courseName,
                           int questionCount, int durationSeconds, int passScore, String description) {
        this.code = code;
        this.name = name;
        this.courseName = courseName;
        this.questionCount = questionCount;
        this.durationSeconds = durationSeconds;
        this.passScore = passScore;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }
    public int getQuestionCount() { return questionCount; }
    public void setQuestionCount(int questionCount) { this.questionCount = questionCount; }
    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }
    public int getPassScore() { return passScore; }
    public void setPassScore(int passScore) { this.passScore = passScore; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
