package com.example.studentmanagement;

import com.example.studentmanagement.dto.StudentRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createStudent_withValidData_returnsCreated() throws Exception {
        StudentRequest request = new StudentRequest();
        request.setFirstName("Test");
        request.setLastName("User");
        request.setEmail("test.user@example.com");
        request.setDateOfBirth(LocalDate.of(2000, 1, 1));
        request.setCourse("Physics");
        request.setEnrollmentDate(LocalDate.of(2022, 8, 1));
        request.setGpa(3.5);

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("test.user@example.com"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void createStudent_withInvalidEmail_returnsBadRequest() throws Exception {
        StudentRequest request = new StudentRequest();
        request.setFirstName("Test");
        request.setLastName("User");
        request.setEmail("not-an-email");
        request.setDateOfBirth(LocalDate.of(2000, 1, 1));
        request.setCourse("Physics");
        request.setEnrollmentDate(LocalDate.of(2022, 8, 1));

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void getStudentById_whenNotFound_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/students/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getAllStudents_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk());
    }

    @Test
    void searchStudents_withKeyword_returnsOk() throws Exception {
        mockMvc.perform(get("/api/v1/students/search").param("keyword", "Science"))
                .andExpect(status().isOk());
    }
}
