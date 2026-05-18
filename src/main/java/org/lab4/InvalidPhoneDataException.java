package org.lab4;

public class InvalidPhoneDataException extends RuntimeException {
    public InvalidPhoneDataException(String message) {
        super(message);
    }
}