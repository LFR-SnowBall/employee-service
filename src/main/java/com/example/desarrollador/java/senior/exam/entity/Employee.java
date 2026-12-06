package com.example.desarrollador.java.senior.exam.entity;


import lombok.*;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.example.desarrollador.java.senior.exam.constants.EmployeeConstants.NAME_MAX_LENGTH;
import static com.example.desarrollador.java.senior.exam.constants.EmployeeConstants.POSITION_MAX_LENGTH;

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
    @Column(name = "firsts_name", nullable = false, length = NAME_MAX_LENGTH)
    private String firstsName;
    @Column(name = "second_name", length = NAME_MAX_LENGTH)
    private String secondName;
    @Column(nullable = false, length = NAME_MAX_LENGTH)
    private String surname;
    @Column(name = "surname_2", length = NAME_MAX_LENGTH)
    private String surname2;
    @Column(nullable = false)
    private Integer age;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Gender gender;
    @Column(nullable = false)
    private LocalDate birthdate;
    @Column(name = "job_position", length = POSITION_MAX_LENGTH)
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


