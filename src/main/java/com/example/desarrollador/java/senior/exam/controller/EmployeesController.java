package com.example.desarrollador.java.senior.exam.controller;

import com.example.desarrollador.java.senior.exam.dto.EmployeeRequest;
import com.example.desarrollador.java.senior.exam.dto.EmployeeRequestList;
import com.example.desarrollador.java.senior.exam.dto.EmployeeResponse;
import com.example.desarrollador.java.senior.exam.service.EmployeesService;
import com.example.desarrollador.java.senior.exam.validation.OnCreate;
import com.example.desarrollador.java.senior.exam.validation.OnUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/employees")
@RequiredArgsConstructor
public class EmployeesController {
    private static final String EMPLOYEE_VALIDATION_ERROR = "Employee[%d]: %s";
    private static final String NAME_REQUIRED_ERROR = "Parameter 'name' must not be blank";

    final EmployeesService employeesService;
    final Validator validator;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public List<EmployeeResponse> create(@RequestBody EmployeeRequestList requests) {
        for (int i = 0; i < requests.size(); i++) {
            Set<ConstraintViolation<EmployeeRequest>> violations =
                    validator.validate(requests.get(i), OnCreate.class);
            if (!violations.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        String.format(EMPLOYEE_VALIDATION_ERROR, i, violations.iterator().next().getMessage()));
            }
        }
        return employeesService.createAll(requests);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<EmployeeResponse> getAll() {
        return employeesService.getAll();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public EmployeeResponse get(@PathVariable Long id) {
        return employeesService.getById(id);
    }

    @GetMapping("/search")
    @ResponseStatus(HttpStatus.OK)
    public List<EmployeeResponse> search(@RequestParam String name) {
        if (name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, NAME_REQUIRED_ERROR);
        }
        return employeesService.searchByName(name);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public EmployeeResponse update(@PathVariable Long id, @RequestBody @Validated(OnUpdate.class) EmployeeRequest request) {
        return employeesService.updateById(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        employeesService.deleteById(id);
    }

}
