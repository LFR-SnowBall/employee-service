package com.example.desarrollador.java.senior.exam.service;

import com.example.desarrollador.java.senior.exam.dto.EmployeeRequest;
import com.example.desarrollador.java.senior.exam.dto.EmployeeRequestList;
import com.example.desarrollador.java.senior.exam.dto.EmployeeResponse;
import com.example.desarrollador.java.senior.exam.entity.Employee;
import com.example.desarrollador.java.senior.exam.entity.Gender;
import com.example.desarrollador.java.senior.exam.exception.EmployeeNotFoundException;
import com.example.desarrollador.java.senior.exam.mapper.EmployeeMapper;
import com.example.desarrollador.java.senior.exam.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeesServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    private EmployeesService employeesService;

    @BeforeEach
    void setUp() {
        employeesService = new EmployeesService(employeeRepository, new EmployeeMapper());
    }

    @Test
    void createAll_savesMappedEmployees() {
        EmployeeRequestList requests = new EmployeeRequestList();
        requests.add(request("Ana", "Perez"));
        requests.add(request("Carlos", "Lopez"));
        when(employeeRepository.saveAll(anyList())).thenReturn(List.of(
                employee(1L, "Ana", "Perez"),
                employee(2L, "Carlos", "Lopez")));

        List<EmployeeResponse> responses = employeesService.createAll(requests);

        assertThat(responses).hasSize(2);
        assertThat(responses)
                .extracting(EmployeeResponse::getFirstsName)
                .containsExactly("Ana", "Carlos");
        verify(employeeRepository).saveAll(anyList());
    }

    @Test
    void getAll_returnsMappedEmployees() {
        when(employeeRepository.findAll()).thenReturn(List.of(
                employee(1L, "Luis", "Real"),
                employee(2L, "Ana", "Perez")));

        List<EmployeeResponse> responses = employeesService.getAll();

        assertThat(responses).hasSize(2);
        assertThat(responses)
                .extracting(EmployeeResponse::getId)
                .containsExactly(1L, 2L);
    }

    @Test
    void getById_returnsMappedEmployee() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee(1L, "Luis", "Real")));

        EmployeeResponse response = employeesService.getById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getFirstsName()).isEqualTo("Luis");
    }

    @Test
    void getById_throwsWhenEmployeeDoesNotExist() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeesService.getById(99L))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void searchByName_passesTheNameToEveryField() {
        when(employeeRepository
                .findByFirstsNameContainingIgnoreCaseOrSecondNameContainingIgnoreCaseOrSurnameContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                        "Luis", "Luis", "Luis", "Luis"))
                .thenReturn(List.of(employee(1L, "Luis", "Real")));

        List<EmployeeResponse> responses = employeesService.searchByName("Luis");

        assertThat(responses).hasSize(1);
        assertThat(responses.get(0).getFirstsName()).isEqualTo("Luis");
        verify(employeeRepository)
                .findByFirstsNameContainingIgnoreCaseOrSecondNameContainingIgnoreCaseOrSurnameContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                        "Luis", "Luis", "Luis", "Luis");
    }

    @Test
    void updateById_appliesOnlyProvidedFieldsAndFlushes() {
        Employee employee = employee(1L, "Luis", "Real");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        EmployeeRequest request = EmployeeRequest.builder()
                .position("Tech Lead")
                .build();

        EmployeeResponse response = employeesService.updateById(1L, request);

        assertThat(response.getPosition()).isEqualTo("Tech Lead");
        assertThat(employee.getFirstsName()).isEqualTo("Luis");
        assertThat(employee.getSurname()).isEqualTo("Real");
        verify(employeeRepository).flush();
    }

    @Test
    void updateById_throwsWhenEmployeeDoesNotExist() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeesService.updateById(99L, EmployeeRequest.builder().position("Tech Lead").build()))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("99");
        verify(employeeRepository, never()).flush();
    }

    @Test
    void deleteById_deletesEmployee() {
        Employee employee = employee(1L, "Luis", "Real");
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        employeesService.deleteById(1L);

        verify(employeeRepository).delete(employee);
    }

    @Test
    void deleteById_throwsWhenEmployeeDoesNotExist() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeesService.deleteById(99L))
                .isInstanceOf(EmployeeNotFoundException.class)
                .hasMessageContaining("99");
        verify(employeeRepository, never()).delete(any());
    }

    private EmployeeRequest request(String firstsName, String surname) {
        return EmployeeRequest.builder()
                .firstsName(firstsName)
                .surname(surname)
                .age(30)
                .gender(Gender.MALE)
                .birthdate(LocalDate.of(1990, 1, 1))
                .build();
    }

    private Employee employee(Long id, String firstsName, String surname) {
        return Employee.builder()
                .id(id)
                .firstsName(firstsName)
                .surname(surname)
                .age(30)
                .gender(Gender.MALE)
                .birthdate(LocalDate.of(1990, 1, 1))
                .position("Backend Engineer")
                .active(true)
                .build();
    }
}