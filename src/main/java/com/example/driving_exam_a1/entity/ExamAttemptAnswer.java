package com.example.driving_exam_a1.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "exam_attempt_answers",
       uniqueConstraints = @UniqueConstraint(columnNames = {"attempt_id", "question_order"}))
public class ExamAttemptAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "attempt_id", nullable = false)
    private ExamAttempt attempt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(name = "question_order", nullable = false)
    private int questionOrder;

    @Column(name = "selected_option_order")
    private Integer selectedOptionOrder;

    @Column(name = "is_correct")
    private Boolean correct;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        updatedAt = Instant.now();
    }

    public ExamAttemptAnswer() {}

    public Long getId() { return id; }
    public ExamAttempt getAttempt() { return attempt; }
    public void setAttempt(ExamAttempt attempt) { this.attempt = attempt; }
    public Question getQuestion() { return question; }
    public void setQuestion(Question question) { this.question = question; }
    public int getQuestionOrder() { return questionOrder; }
    public void setQuestionOrder(int questionOrder) { this.questionOrder = questionOrder; }
    public Integer getSelectedOptionOrder() { return selectedOptionOrder; }
    public void setSelectedOptionOrder(Integer selectedOptionOrder) { this.selectedOptionOrder = selectedOptionOrder; }
    public Boolean getCorrect() { return correct; }
    public void setCorrect(Boolean correct) { this.correct = correct; }
    public Instant getUpdatedAt() { return updatedAt; }
}
