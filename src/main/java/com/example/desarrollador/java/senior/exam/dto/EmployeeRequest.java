package com.example.desarrollador.java.senior.exam.dto;

import com.example.desarrollador.java.senior.exam.entity.Gender;
import com.example.desarrollador.java.senior.exam.validation.OnCreate;
import com.example.desarrollador.java.senior.exam.validation.OnUpdate;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import javax.validation.constraints.*;
import java.time.LocalDate;

import static com.example.desarrollador.java.senior.exam.constants.EmployeeConstants.DATE_PATTERN;
import static com.example.desarrollador.java.senior.exam.constants.EmployeeConstants.MIN_AGE;
import static com.example.desarrollador.java.senior.exam.constants.EmployeeConstants.NAME_MAX_LENGTH;
import static com.example.desarrollador.java.senior.exam.constants.EmployeeConstants.POSITION_MAX_LENGTH;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeRequest {
    private static final String AT_LEAST_ONE_FIELD_MESSAGE = "At least one field must be provided";

    @NotBlank(groups = OnCreate.class)
    @Size(max = NAME_MAX_LENGTH, groups = {OnCreate.class, OnUpdate.class})
    private String firstsName;
    @Size(max = NAME_MAX_LENGTH, groups = {OnCreate.class, OnUpdate.class})
    private String secondName;
    @NotBlank(groups = OnCreate.class)
    @Size(max = NAME_MAX_LENGTH, groups = {OnCreate.class, OnUpdate.class})
    private String surname;
    @Size(max = NAME_MAX_LENGTH, groups = {OnCreate.class, OnUpdate.class})
    private String surname2;
    @NotNull(groups = OnCreate.class)
    @Min(value = MIN_AGE, groups = {OnCreate.class, OnUpdate.class})
    private Integer age;
    @NotNull(groups = OnCreate.class)
    private Gender gender;
    @NotNull(groups = OnCreate.class)
    @Past(groups = {OnCreate.class, OnUpdate.class})
    @JsonFormat(pattern = DATE_PATTERN)
    @Schema(description = "Date in dd-MM-yyyy format")
    private LocalDate birthdate;
    @Size(max = POSITION_MAX_LENGTH, groups = {OnCreate.class, OnUpdate.class})
    private String position;
    private Boolean active;

    @AssertTrue(groups = OnUpdate.class, message = AT_LEAST_ONE_FIELD_MESSAGE)
    @JsonIgnore
    public boolean isAnyFieldPresent() {
        return firstsName != null || secondName != null || surname != null
                || surname2 != null || age != null || gender != null
                || birthdate != null || position != null || active != null;
    }

}
