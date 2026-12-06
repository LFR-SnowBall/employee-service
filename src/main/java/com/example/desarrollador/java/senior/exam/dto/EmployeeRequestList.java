package com.example.desarrollador.java.senior.exam.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.ArrayList;

@JsonDeserialize(using = EmployeeRequestListDeserializer.class)
public class EmployeeRequestList extends ArrayList<EmployeeRequest> {
    @Override
    @JsonIgnore
    @Schema(hidden = true)
    public boolean isEmpty() {
        return super.isEmpty();
    }
}
