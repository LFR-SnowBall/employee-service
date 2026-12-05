package com.example.desarrollador.java.senior.exam.repository;

import com.example.desarrollador.java.senior.exam.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByFirstsNameContainingIgnoreCaseOrSecondNameContainingIgnoreCaseOrSurnameContainingIgnoreCaseOrSurname2ContainingIgnoreCase(String firstsName, String secondName, String surname, String surname2);
}
