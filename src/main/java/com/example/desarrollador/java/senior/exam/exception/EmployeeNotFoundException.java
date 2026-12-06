package com.example.desarrollador.java.senior.exam.exception;

public class EmployeeNotFoundException extends RuntimeException {
    private static final String MESSAGE = "Employee not found with id %d";

    public EmployeeNotFoundException(Long id) {
        super(String.format(MESSAGE, id));
    }
}
