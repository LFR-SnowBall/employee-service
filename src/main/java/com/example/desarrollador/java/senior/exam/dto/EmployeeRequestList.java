package com.example.desarrollador.java.senior.exam.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import java.util.ArrayList;

@JsonDeserialize(using = EmployeeRequestListDeserializer.class)
public class EmployeeRequestList extends ArrayList<EmployeeRequest> {
}
