package com.example.desarrollador.java.senior.exam.service;

import com.example.desarrollador.java.senior.exam.dto.EmployeeRequest;
import com.example.desarrollador.java.senior.exam.dto.EmployeeRequestList;
import com.example.desarrollador.java.senior.exam.dto.EmployeeResponse;
import com.example.desarrollador.java.senior.exam.entity.Employee;
import com.example.desarrollador.java.senior.exam.mapper.EmployeeMapper;
import com.example.desarrollador.java.senior.exam.repository.EmployeeRepository;
import com.example.desarrollador.java.senior.exam.exception.EmployeeNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeesService {
    final EmployeeRepository employeeRepository;
    final EmployeeMapper employeeMapper;


    @Transactional
    public List<EmployeeResponse> createAll(EmployeeRequestList requestList) {
        List<Employee> employees = requestList.stream().map(employeeMapper::toEntity).toList();
        return employeeRepository.saveAll(employees).stream()
                .map(employeeMapper::toResponse).toList();

    }

    public List<EmployeeResponse> getAll() {
        return employeeRepository.findAll().stream()
                .map(employeeMapper::toResponse).toList();
    }


    public EmployeeResponse getById(Long id) {
        return employeeRepository.findById(id)
                .map(employeeMapper::toResponse)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    public List<EmployeeResponse> searchByName(String name) {
        return employeeRepository
                .findByFirstsNameContainingIgnoreCaseOrSecondNameContainingIgnoreCaseOrSurnameContainingIgnoreCaseOrSurname2ContainingIgnoreCase(name, name, name, name)
                .stream()
                .map(employeeMapper::toResponse)
                .toList();
    }

    @Transactional
    public EmployeeResponse updateById(Long id, EmployeeRequest employeeRequest) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
        employeeMapper.applyPartial(employee, employeeRequest);
        employeeRepository.flush();
        return employeeMapper.toResponse(employee);
    }

    @Transactional
    public void deleteById(Long id) {
        employeeRepository.delete(
                employeeRepository.findById(id)
                        .orElseThrow(() -> new EmployeeNotFoundException(id)));
    }


}
