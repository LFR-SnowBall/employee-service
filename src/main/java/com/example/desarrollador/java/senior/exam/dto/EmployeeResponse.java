package com.example.desarrollador.java.senior.exam.dto;

import com.example.desarrollador.java.senior.exam.entity.Gender;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.example.desarrollador.java.senior.exam.constants.EmployeeConstants.DATE_PATTERN;
import static com.example.desarrollador.java.senior.exam.constants.EmployeeConstants.TIMESTAMP_PATTERN;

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
    @JsonFormat(pattern = DATE_PATTERN)
    private LocalDate birthdate;
    private String position;
    private Boolean active;
    @JsonFormat(pattern = TIMESTAMP_PATTERN)
    private LocalDateTime hireDate;
    @JsonFormat(pattern = TIMESTAMP_PATTERN)
    private LocalDateTime createdAt;
    @JsonFormat(pattern = TIMESTAMP_PATTERN)
    private LocalDateTime updatedAt;
}
