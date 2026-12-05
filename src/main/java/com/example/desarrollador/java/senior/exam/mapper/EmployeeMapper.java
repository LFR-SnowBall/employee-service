package com.example.desarrollador.java.senior.exam.mapper;

import com.example.desarrollador.java.senior.exam.dto.EmployeeRequest;
import com.example.desarrollador.java.senior.exam.dto.EmployeeResponse;
import com.example.desarrollador.java.senior.exam.entity.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {
    public Employee toEntity(EmployeeRequest request) {
        return Employee.builder()
                .firstsName(request.getFirstsName())
                .secondName(request.getSecondName())
                .surname(request.getSurname())
                .surname2(request.getSurname2())
                .age(request.getAge())
                .gender(request.getGender())
                .birthdate(request.getBirthdate())
                .position(request.getPosition())
                .active(request.getActive() == null || request.getActive())
                .build();
    }

    public EmployeeResponse toResponse(Employee employee) {
        return EmployeeResponse.builder()
                .id(employee.getId())
                .firstsName(employee.getFirstsName())
                .secondName(employee.getSecondName())
                .surname(employee.getSurname())
                .surname2(employee.getSurname2())
                .age(employee.getAge())
                .gender(employee.getGender())
                .birthdate(employee.getBirthdate())
                .position(employee.getPosition())
                .hireDate(employee.getHireDate())
                .createdAt(employee.getCreatedAt())
                .updatedAt(employee.getUpdatedAt())
                .active(employee.getActive())
                .build();
    }

    public void applyPartial(Employee employee, EmployeeRequest request) {
        if (request.getFirstsName() != null) employee.setFirstsName(request.getFirstsName());
        if (request.getSecondName() != null) employee.setSecondName(request.getSecondName());
        if (request.getSurname() != null) employee.setSurname(request.getSurname());
        if (request.getSurname2() != null) employee.setSurname2(request.getSurname2());
        if (request.getAge() != null) employee.setAge(request.getAge());
        if (request.getGender() != null) employee.setGender(request.getGender());
        if (request.getBirthdate() != null) employee.setBirthdate(request.getBirthdate());
        if (request.getPosition() != null) employee.setPosition(request.getPosition());
        if (request.getActive() != null) employee.setActive(request.getActive());
    }
}
