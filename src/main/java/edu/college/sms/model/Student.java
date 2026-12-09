package edu.college.sms.model;

import java.time.LocalDate;

public record Student(
        long id,
        String usn,
        String fullName,
        String email,
        String department,
        int semester,
        LocalDate birthDate,
        String phone
) {
}
