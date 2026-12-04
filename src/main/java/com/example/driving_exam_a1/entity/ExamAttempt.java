package com.example.driving_exam_a1.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "exam_attempts")
public class ExamAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "category_code", nullable = false, length = 10)
    private String categoryCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_set_id")
    private ExamSet examSet;

    @Column(name = "exam_mode", nullable = false, length = 50)
    private String examMode;

    @Column(name = "total_questions", nullable = false)
    private int totalQuestions;

    @Column(name = "duration_seconds", nullable = false)
    private int durationSeconds;

    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "status", nullable = false, length = 20)
    private String status;

    @Column(name = "question_order_json", nullable = false, columnDefinition = "TEXT")
    private String questionOrderJson;

    public ExamAttempt() {}

    public Long getId() { return id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getCategoryCode() { return categoryCode; }
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
    public ExamSet getExamSet() { return examSet; }
    public void setExamSet(ExamSet examSet) { this.examSet = examSet; }
    public String getExamMode() { return examMode; }
    public void setExamMode(String examMode) { this.examMode = examMode; }
    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }
    public int getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(int durationSeconds) { this.durationSeconds = durationSeconds; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getQuestionOrderJson() { return questionOrderJson; }
    public void setQuestionOrderJson(String questionOrderJson) { this.questionOrderJson = questionOrderJson; }
}
