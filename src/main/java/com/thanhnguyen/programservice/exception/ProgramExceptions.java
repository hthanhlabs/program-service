package com.thanhnguyen.programservice.exception;

public class ProgramExceptions {

    private ProgramExceptions() {
    }

    public static class DuplicateProgramCodeException extends RuntimeException {
        public DuplicateProgramCodeException(String message) {
            super(message);
        }
    }

    public static class ProgramNotFoundException extends RuntimeException {
        public ProgramNotFoundException(String message) {
            super(message);
        }
    }

    public static class AccessDeniedException extends RuntimeException {
        public AccessDeniedException(String message) {
            super(message);
        }
    }
}
