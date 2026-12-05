package com.example.desarrollador.java.senior.exam.entity;


import lombok.*;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "firsts_name", nullable = false)
    private String firstsName;
    @Column(name = "second_name")
    private String secondName;
    @Column(nullable = false)
    private String surname;
    @Column(name = "surname_2")
    private String surname2;
    @Column(nullable = false)
    private Integer age;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Gender gender;
    @Column(nullable = false)
    private LocalDate birthdate;
    @Column(name = "job_position")
    private String position;
    @Column(name = "hire_date", nullable = false)
    private LocalDateTime hireDate;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    @Column(nullable = false)
    private Boolean active;


    @PrePersist
    private void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.hireDate = now;
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    private void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}


