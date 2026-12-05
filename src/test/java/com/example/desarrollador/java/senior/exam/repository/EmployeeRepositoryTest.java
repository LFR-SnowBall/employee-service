package com.example.desarrollador.java.senior.exam.repository;

import com.example.desarrollador.java.senior.exam.entity.Employee;
import com.example.desarrollador.java.senior.exam.entity.Gender;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void searchByName_matchesAnyNameFieldIgnoringCase() {
        persist("Luis", "Fernando", "Real", "Garcia");
        persist("Ana", "Luis", "Perez", null);
        persist("Carlos", "Mendoza", "Lopez", "Ruiz");
        entityManager.flush();

        List<Employee> matches = employeeRepository
                .findByFirstsNameContainingIgnoreCaseOrSecondNameContainingIgnoreCaseOrSurnameContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                        "LUIS", "LUIS", "LUIS", "LUIS");

        assertThat(matches)
                .extracting(Employee::getFirstsName)
                .containsExactlyInAnyOrder("Luis", "Ana");
    }

    @Test
    void searchByName_returnsEmptyWhenNothingMatches() {
        persist("Luis", "Fernando", "Real", "Garcia");
        entityManager.flush();

        List<Employee> matches = employeeRepository
                .findByFirstsNameContainingIgnoreCaseOrSecondNameContainingIgnoreCaseOrSurnameContainingIgnoreCaseOrSurname2ContainingIgnoreCase(
                        "zzz", "zzz", "zzz", "zzz");

        assertThat(matches).isEmpty();
    }

    private void persist(String firstsName, String secondName, String surname, String surname2) {
        entityManager.persist(Employee.builder()
                .firstsName(firstsName)
                .secondName(secondName)
                .surname(surname)
                .surname2(surname2)
                .age(30)
                .gender(Gender.MALE)
                .birthdate(LocalDate.of(1990, 1, 1))
                .active(true)
                .build());
    }
}