package com.example.driving_exam_a1.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "sbd", nullable = false, unique = true, length = 30)
    private String sbd;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "birth_date", length = 20)
    private String birthDate;

    @Column(name = "id_number", length = 30)
    private String idNumber;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "training_unit", length = 200)
    private String trainingUnit;

    @Column(name = "default_category_code", length = 10)
    private String defaultCategoryCode;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public User() {}

    public User(String sbd, String fullName, String birthDate, String idNumber,
                String address, String trainingUnit, String defaultCategoryCode) {
        this.sbd = sbd;
        this.fullName = fullName;
        this.birthDate = birthDate;
        this.idNumber = idNumber;
        this.address = address;
        this.trainingUnit = trainingUnit;
        this.defaultCategoryCode = defaultCategoryCode;
    }

    public Long getId() { return id; }
    public String getSbd() { return sbd; }
    public void setSbd(String sbd) { this.sbd = sbd; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getBirthDate() { return birthDate; }
    public void setBirthDate(String birthDate) { this.birthDate = birthDate; }
    public String getIdNumber() { return idNumber; }
    public void setIdNumber(String idNumber) { this.idNumber = idNumber; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getTrainingUnit() { return trainingUnit; }
    public void setTrainingUnit(String trainingUnit) { this.trainingUnit = trainingUnit; }
    public String getDefaultCategoryCode() { return defaultCategoryCode; }
    public void setDefaultCategoryCode(String defaultCategoryCode) { this.defaultCategoryCode = defaultCategoryCode; }
    public Instant getCreatedAt() { return createdAt; }
}
