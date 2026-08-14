package com.example.studentmanagement.config;

import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

/**
 * Seeds a few sample students on startup so the API has data to query immediately.
 * Safe to delete this class if you don't want sample data.
 */
@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seedData(StudentRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }

            repository.save(Student.builder()
                    .firstName("Ananya")
                    .lastName("Sharma")
                    .email("ananya.sharma@example.com")
                    .phoneNumber("+91-9876543210")
                    .dateOfBirth(LocalDate.of(2002, 4, 12))
                    .course("Computer Science")
                    .enrollmentDate(LocalDate.of(2021, 8, 1))
                    .gpa(3.8)
                    .status(Student.StudentStatus.ACTIVE)
                    .build());

            repository.save(Student.builder()
                    .firstName("Rahul")
                    .lastName("Verma")
                    .email("rahul.verma@example.com")
                    .phoneNumber("+91-9123456780")
                    .dateOfBirth(LocalDate.of(2001, 11, 3))
                    .course("Mechanical Engineering")
                    .enrollmentDate(LocalDate.of(2020, 8, 1))
                    .gpa(3.4)
                    .status(Student.StudentStatus.ACTIVE)
                    .build());

            repository.save(Student.builder()
                    .firstName("Priya")
                    .lastName("Nair")
                    .email("priya.nair@example.com")
                    .phoneNumber("+91-9988776655")
                    .dateOfBirth(LocalDate.of(1999, 6, 22))
                    .course("Computer Science")
                    .enrollmentDate(LocalDate.of(2018, 8, 1))
                    .gpa(3.9)
                    .status(Student.StudentStatus.GRADUATED)
                    .build());
        };
    }
}
