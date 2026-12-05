package com.example.desarrollador.java.senior.exam.mapper;

import com.example.desarrollador.java.senior.exam.dto.EmployeeRequest;
import com.example.desarrollador.java.senior.exam.dto.EmployeeResponse;
import com.example.desarrollador.java.senior.exam.entity.Employee;
import com.example.desarrollador.java.senior.exam.entity.Gender;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class EmployeeMapperTest {

    private final EmployeeMapper employeeMapper = new EmployeeMapper();

    @Test
    void toEntity_defaultsActiveToTrue() {
        EmployeeRequest request = EmployeeRequest.builder()
                .firstsName("Luis")
                .surname("Real")
                .age(30)
                .gender(Gender.MALE)
                .birthdate(LocalDate.of(1990, 1, 1))
                .build();

        Employee employee = employeeMapper.toEntity(request);

        assertThat(employee.getActive()).isTrue();
    }

    @Test
    void applyPartial_ignoresNullFields() {
        Employee employee = Employee.builder()
                .firstsName("Luis")
                .surname("Real")
                .age(30)
                .gender(Gender.MALE)
                .birthdate(LocalDate.of(1990, 1, 1))
                .active(true)
                .build();
        EmployeeRequest request = EmployeeRequest.builder()
                .firstsName("Luis Fernando")
                .build();

        employeeMapper.applyPartial(employee, request);

        assertThat(employee.getFirstsName()).isEqualTo("Luis Fernando");
        assertThat(employee.getSurname()).isEqualTo("Real");
        assertThat(employee.getAge()).isEqualTo(30);
        assertThat(employee.getActive()).isTrue();
    }

    @Test
    void toEntity_keepsExplicitInactiveValue() {
        EmployeeRequest request = EmployeeRequest.builder()
                .firstsName("Luis")
                .surname("Real")
                .age(30)
                .gender(Gender.MALE)
                .birthdate(LocalDate.of(1990, 1, 1))
                .active(false)
                .build();

        Employee employee = employeeMapper.toEntity(request);

        assertThat(employee.getActive()).isFalse();
    }

    @Test
    void toResponse_mapsAllFields() {
        LocalDateTime hireDate = LocalDateTime.of(2020, 1, 2, 9, 0);
        LocalDateTime createdAt = hireDate.plusMinutes(1);
        LocalDateTime updatedAt = hireDate.plusDays(1);
        Employee employee = Employee.builder()
                .id(7L)
                .firstsName("Luis")
                .secondName("Fernando")
                .surname("Real")
                .surname2("Jaimes")
                .age(28)
                .gender(Gender.MALE)
                .birthdate(LocalDate.of(1997, 10, 24))
                .position("Backend Engineer")
                .hireDate(hireDate)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .active(false)
                .build();

        EmployeeResponse response = employeeMapper.toResponse(employee);

        assertThat(response.getId()).isEqualTo(7L);
        assertThat(response.getFirstsName()).isEqualTo("Luis");
        assertThat(response.getSecondName()).isEqualTo("Fernando");
        assertThat(response.getSurname()).isEqualTo("Real");
        assertThat(response.getSurname2()).isEqualTo("Jaimes");
        assertThat(response.getAge()).isEqualTo(28);
        assertThat(response.getGender()).isEqualTo(Gender.MALE);
        assertThat(response.getBirthdate()).isEqualTo(LocalDate.of(1997, 10, 24));
        assertThat(response.getPosition()).isEqualTo("Backend Engineer");
        assertThat(response.getHireDate()).isEqualTo(hireDate);
        assertThat(response.getCreatedAt()).isEqualTo(createdAt);
        assertThat(response.getUpdatedAt()).isEqualTo(updatedAt);
        assertThat(response.getActive()).isFalse();
    }

    @Test
    void applyPartial_canDeactivateEmployee() {
        Employee employee = Employee.builder()
                .firstsName("Luis")
                .surname("Real")
                .age(30)
                .gender(Gender.MALE)
                .birthdate(LocalDate.of(1990, 1, 1))
                .active(true)
                .build();
        EmployeeRequest request = EmployeeRequest.builder()
                .active(false)
                .build();

        employeeMapper.applyPartial(employee, request);

        assertThat(employee.getActive()).isFalse();
        assertThat(employee.getFirstsName()).isEqualTo("Luis");
    }
}