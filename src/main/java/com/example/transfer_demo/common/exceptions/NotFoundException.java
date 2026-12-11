package com.example.transfer_demo.common.exceptions;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String what, Long id) {
        super(what + " " + id + " not found");
    }
}
