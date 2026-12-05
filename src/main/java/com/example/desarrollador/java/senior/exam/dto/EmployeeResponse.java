package com.example.desarrollador.java.senior.exam.dto;

import com.example.desarrollador.java.senior.exam.entity.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
public class EmployeeResponse {
    private Long id;
    private String firstsName;
    private String secondName;
    private String surname;
    private String surname2;
    private Integer age;
    private Gender gender;
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate birthdate;
    private String position;
    private Boolean active;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime hireDate;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime createdAt;
    @JsonFormat(pattern = "dd-MM-yyyy HH:mm:ss")
    private LocalDateTime updatedAt;
}
