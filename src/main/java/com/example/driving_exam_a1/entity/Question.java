package com.example.driving_exam_a1.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_number", unique = true)
    private Integer questionNumber;

    @Column(name = "category_code", nullable = false, length = 10)
    private String categoryCode;

    @Column(name = "topic", nullable = false, length = 60)
    private String topic;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Column(name = "is_critical", nullable = false)
    private boolean critical;

    @Column(name = "is_moto_eligible", nullable = false)
    private boolean motoEligible = true;

    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("optionOrder ASC")
    private List<Answer> answers = new ArrayList<>();

    public Question() {}

    public Question(Integer questionNumber, String categoryCode, String topic,
                    String content, String imageUrl, boolean critical, String explanation) {
        this.questionNumber = questionNumber;
        this.categoryCode = categoryCode;
        this.topic = topic;
        this.content = content;
        this.imageUrl = imageUrl;
        this.critical = critical;
        this.explanation = explanation;
    }

    public void addAnswer(Answer answer) {
        answer.setQuestion(this);
        this.answers.add(answer);
    }

    public Long getId() { return id; }
    public Integer getQuestionNumber() { return questionNumber; }
    public void setQuestionNumber(Integer questionNumber) { this.questionNumber = questionNumber; }
    public String getCategoryCode() { return categoryCode; }
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public boolean isCritical() { return critical; }
    public void setCritical(boolean critical) { this.critical = critical; }
    public boolean isMotoEligible() { return motoEligible; }
    public void setMotoEligible(boolean motoEligible) { this.motoEligible = motoEligible; }
    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
    public List<Answer> getAnswers() { return answers; }
}
