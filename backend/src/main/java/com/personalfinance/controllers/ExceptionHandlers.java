package com.personalfinance.controllers;

import com.personalfinance.exceptions.ResourceNotFoundException;
import java.time.Instant;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Converts expected application errors into consistent API responses. */
@RestControllerAdvice
public class ExceptionHandlers {

    /** Returns a 400 response when request data is invalid. */
    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentNotValidException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Problem invalid(Exception exception) {
        return new Problem("INVALID_REQUEST", exception.getMessage(), Instant.now());
    }

    /** Returns a 404 response when a requested resource cannot be found. */
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    Problem absent(Exception exception) {
        return new Problem("NOT_FOUND", exception.getMessage(), Instant.now());
    }

    /** Standard error body returned by this API. */
    public record Problem(String code, String detail, Instant timestamp) {
    }
}
