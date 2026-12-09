package edu.college.sms.model;

public record Subject(
        long id,
        String subjectCode,
        String subjectName,
        String department,
        int semester
) {
    @Override
    public String toString() {
        return subjectCode + " - " + subjectName;
    }
}
