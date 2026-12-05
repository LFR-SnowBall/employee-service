package com.example.desarrollador.java.senior.exam.dto;

import com.example.desarrollador.java.senior.exam.entity.Gender;
import com.example.desarrollador.java.senior.exam.validation.OnCreate;
import com.example.desarrollador.java.senior.exam.validation.OnUpdate;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import javax.validation.constraints.*;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeRequest {
    @NotBlank(groups = OnCreate.class)
    @Size(max = 60, groups = {OnCreate.class, OnUpdate.class})
    private String firstsName;
    @Size(max = 60, groups = {OnCreate.class, OnUpdate.class})
    private String secondName;
    @NotBlank(groups = OnCreate.class)
    @Size(max = 60, groups = {OnCreate.class, OnUpdate.class})
    private String surname;
    @Size(max = 60, groups = {OnCreate.class, OnUpdate.class})
    private String surname2;
    @NotNull(groups = OnCreate.class)
    @Min(value = 0, groups = {OnCreate.class, OnUpdate.class})
    private Integer age;
    @NotNull(groups = OnCreate.class)
    private Gender gender;
    @NotNull(groups = OnCreate.class)
    @Past(groups = {OnCreate.class, OnUpdate.class})
    @JsonFormat(pattern = "dd-MM-yyyy")
    private LocalDate birthdate;
    @Size(max = 80, groups = {OnCreate.class, OnUpdate.class})
    private String position;
    private Boolean active;

    @AssertTrue(groups = OnUpdate.class, message = "At least one field must be provided")
    @JsonIgnore
    public boolean isAnyFieldPresent() {
        return firstsName != null || secondName != null || surname != null
                || surname2 != null || age != null || gender != null
                || birthdate != null || position != null || active != null;
    }

}
