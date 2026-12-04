package com.example.driving_exam_a1.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "exam_sets")
public class ExamSet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "category_code", nullable = false, length = 10)
    private String categoryCode;

    @Column(name = "question_ids_json", nullable = false, columnDefinition = "TEXT")
    private String questionIdsJson;

    public ExamSet() {}

    public ExamSet(String code, String name, String categoryCode, String questionIdsJson) {
        this.code = code;
        this.name = name;
        this.categoryCode = categoryCode;
        this.questionIdsJson = questionIdsJson;
    }

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategoryCode() { return categoryCode; }
    public void setCategoryCode(String categoryCode) { this.categoryCode = categoryCode; }
    public String getQuestionIdsJson() { return questionIdsJson; }
    public void setQuestionIdsJson(String questionIdsJson) { this.questionIdsJson = questionIdsJson; }
}
