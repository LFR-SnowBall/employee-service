package com.example.desarrollador.java.senior.exam.controller;

import com.example.desarrollador.java.senior.exam.dto.EmployeeRequest;
import com.example.desarrollador.java.senior.exam.dto.EmployeeRequestList;
import com.example.desarrollador.java.senior.exam.dto.EmployeeResponse;
import com.example.desarrollador.java.senior.exam.exception.EmployeeNotFoundException;
import com.example.desarrollador.java.senior.exam.service.EmployeesService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeesController.class)
@AutoConfigureMockMvc(addFilters = false)
class EmployeesControllerTest {

    private static final String VALID_EMPLOYEE = """
            {
              "firstsName": "Luis",
              "secondName": "Fernando",
              "surname": "Real",
              "surname2": "Jaimes",
              "age": 28,
              "gender": "MALE",
              "birthdate": "24-10-1997",
              "position": "Backend Engineer"
            }
            """;

    private static final String SECOND_EMPLOYEE = """
            {
              "firstsName": "Carlos",
              "surname": "Lopez",
              "age": 41,
              "gender": "MALE",
              "birthdate": "11-01-1985",
              "active": false
            }
            """;

    private static final String EMPLOYEE_WITHOUT_SURNAME = """
            {
              "firstsName": "Ana",
              "age": 29,
              "gender": "FEMALE",
              "birthdate": "02-09-1997"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeesService employeesService;

    @Test
    void getAll_returnsEmployees() throws Exception {
        when(employeesService.getAll()).thenReturn(List.of(response(1L, "Luis")));

        mockMvc.perform(get("/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstsName").value("Luis"));
    }

    @Test
    void getById_returnsEmployee() throws Exception {
        when(employeesService.getById(1L)).thenReturn(response(1L, "Luis"));

        mockMvc.perform(get("/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstsName").value("Luis"));
    }

    @Test
    void getById_returnsNotFoundWhenEmployeeDoesNotExist() throws Exception {
        when(employeesService.getById(99L)).thenThrow(new EmployeeNotFoundException(99L));

        mockMvc.perform(get("/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Employee not found with id 99"))
                .andExpect(jsonPath("$.path").value("/employees/99"));
    }

    @Test
    void create_acceptsASingleEmployee() throws Exception {
        when(employeesService.createAll(any(EmployeeRequestList.class)))
                .thenReturn(List.of(response(1L, "Luis")));

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_EMPLOYEE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstsName").value("Luis"));
    }

    @Test
    void create_acceptsAnArrayOfEmployees() throws Exception {
        when(employeesService.createAll(any(EmployeeRequestList.class)))
                .thenReturn(List.of(response(1L, "Luis"), response(2L, "Carlos")));

        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[" + VALID_EMPLOYEE + "," + SECOND_EMPLOYEE + "]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].firstsName").value("Carlos"));
    }

    @Test
    void create_reportsTheFailingIndexInABulkRequest() throws Exception {
        mockMvc.perform(post("/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[" + VALID_EMPLOYEE + "," + EMPLOYEE_WITHOUT_SURNAME + "]"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Employee[1]: must not be blank"));

        verifyNoInteractions(employeesService);
    }

    @Test
    void search_returnsMatchingEmployees() throws Exception {
        when(employeesService.searchByName("luis")).thenReturn(List.of(response(1L, "Luis")));

        mockMvc.perform(get("/employees/search").param("name", "luis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1));
    }

    @Test
    void search_rejectsABlankName() throws Exception {
        mockMvc.perform(get("/employees/search").param("name", "   "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Parameter 'name' must not be blank"));

        verifyNoInteractions(employeesService);
    }

    @Test
    void update_appliesAPartialBody() throws Exception {
        when(employeesService.updateById(eq(1L), any(EmployeeRequest.class)))
                .thenReturn(response(1L, "Luis"));

        mockMvc.perform(put("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "position": "Tech Lead",
                                  "active": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(employeesService).updateById(eq(1L), any(EmployeeRequest.class));
    }

    @Test
    void update_rejectsAnEmptyBody() throws Exception {
        mockMvc.perform(put("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("anyFieldPresent: At least one field must be provided"));

        verifyNoInteractions(employeesService);
    }

    @Test
    void delete_returnsNoContent() throws Exception {
        mockMvc.perform(delete("/employees/1"))
                .andExpect(status().isNoContent());

        verify(employeesService).deleteById(1L);
    }

    @Test
    void patch_returnsMethodNotAllowed() throws Exception {
        mockMvc.perform(patch("/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405));
    }

    @Test
    void update_returnsUnsupportedMediaTypeForPlainText() throws Exception {
        mockMvc.perform(put("/employees/1")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("position=Tech Lead"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.path").value("/employees/1"));
    }

    private EmployeeResponse response(Long id, String firstsName) {
        return EmployeeResponse.builder()
                .id(id)
                .firstsName(firstsName)
                .build();
    }
}