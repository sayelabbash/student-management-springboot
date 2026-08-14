package com.example.studentmanagement.service;

import com.example.studentmanagement.dto.StudentRequest;
import com.example.studentmanagement.exception.DuplicateResourceException;
import com.example.studentmanagement.exception.ResourceNotFoundException;
import com.example.studentmanagement.model.Student;
import com.example.studentmanagement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;

    public Student createStudent(StudentRequest request) {
        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "A student with email '" + request.getEmail() + "' already exists");
        }

        Student student = mapToEntity(request, new Student());
        return studentRepository.save(student);
    }

    @Transactional(readOnly = true)
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forStudent(id));
    }

    public Student updateStudent(Long id, StudentRequest request) {
        Student existing = studentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.forStudent(id));

        // If email is changing, make sure the new one isn't already taken by someone else
        if (!existing.getEmail().equalsIgnoreCase(request.getEmail())
                && studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                    "A student with email '" + request.getEmail() + "' already exists");
        }

        mapToEntity(request, existing);
        return studentRepository.save(existing);
    }

    public void deleteStudent(Long id) {
        if (!studentRepository.existsById(id)) {
            throw ResourceNotFoundException.forStudent(id);
        }
        studentRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<Student> getStudentsByCourse(String course) {
        return studentRepository.findByCourseIgnoreCase(course);
    }

    @Transactional(readOnly = true)
    public List<Student> searchStudents(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        return studentRepository.searchByNameOrCourse(keyword.trim());
    }

    @Transactional(readOnly = true)
    public List<Student> getStudentsByStatus(String status) {
        Student.StudentStatus studentStatus;
        try {
            studentStatus = Student.StudentStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid status: " + status +
                    ". Valid values are: ACTIVE, GRADUATED, SUSPENDED, WITHDRAWN");
        }
        return studentRepository.findByStatus(studentStatus);
    }

    private Student mapToEntity(StudentRequest request, Student student) {
        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setEmail(request.getEmail());
        student.setPhoneNumber(request.getPhoneNumber());
        student.setDateOfBirth(request.getDateOfBirth());
        student.setCourse(request.getCourse());
        student.setEnrollmentDate(request.getEnrollmentDate());
        student.setGpa(request.getGpa());

        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            try {
                student.setStatus(Student.StudentStatus.valueOf(request.getStatus().toUpperCase()));
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException("Invalid status: " + request.getStatus() +
                        ". Valid values are: ACTIVE, GRADUATED, SUSPENDED, WITHDRAWN");
            }
        } else if (student.getStatus() == null) {
            student.setStatus(Student.StudentStatus.ACTIVE);
        }

        return student;
    }
}
