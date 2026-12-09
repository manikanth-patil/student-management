package edu.college.sms.exception;

public final class DuplicateUsnException extends AppException {
    public DuplicateUsnException(String usn) {
        super("A student with USN " + usn + " already exists.");
    }
}
