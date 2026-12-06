package com.example.desarrollador.java.senior.exam.controller;

import com.example.desarrollador.java.senior.exam.dto.EmployeeRequest;
import com.example.desarrollador.java.senior.exam.dto.EmployeeRequestList;
import com.example.desarrollador.java.senior.exam.dto.EmployeeResponse;
import com.example.desarrollador.java.senior.exam.service.EmployeesService;
import com.example.desarrollador.java.senior.exam.validation.OnCreate;
import com.example.desarrollador.java.senior.exam.validation.OnUpdate;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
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
    private static final String CREATE_REQUEST_EXAMPLE = """
            [
              {
                "firstsName": "Luis",
                "secondName": "Fernando",
                "surname": "Real",
                "surname2": "Jaimes",
                "age": 28,
                "gender": "MALE",
                "birthdate": "24-10-1997",
                "position": "Backend Engineer",
                "active": true
              }
            ]
            """;
    private static final String UPDATE_REQUEST_EXAMPLE = """
            {
              "position": "Senior Backend Engineer",
              "active": false
            }
            """;

    final EmployeesService employeesService;
    final Validator validator;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(
                    mediaType = "application/json",
                    array = @ArraySchema(schema = @Schema(implementation = EmployeeRequest.class)),
                    examples = @ExampleObject(name = "Employee list", value = CREATE_REQUEST_EXAMPLE)))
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
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = EmployeeRequest.class),
                    examples = @ExampleObject(name = "Partial update", value = UPDATE_REQUEST_EXAMPLE)))
    public EmployeeResponse update(@PathVariable Long id, @RequestBody @Validated(OnUpdate.class) EmployeeRequest request) {
        return employeesService.updateById(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        employeesService.deleteById(id);
    }

}
