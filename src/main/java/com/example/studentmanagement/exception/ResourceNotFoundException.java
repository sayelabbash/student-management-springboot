package com.example.studentmanagement.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException forStudent(Long id) {
        return new ResourceNotFoundException("Student not found with id: " + id);
    }
}
