package com.tirth.TaskManagementBackendApp.exceptions;

import com.tirth.TaskManagementBackendApp.dtos.ErrorResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleUserNotFoundException(UserNotFoundException exception) {
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.NOT_FOUND, exception.getMessage()),
                HttpStatus.NOT_FOUND
        );
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDTO> handleUserAlreadyExistsException(UserAlreadyExistsException exception) {
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.CONFLICT, exception.getMessage()),
                HttpStatus.CONFLICT
        );
    }

    @ExceptionHandler(PasswordMissMatchException.class)
    public ResponseEntity<ErrorResponseDTO> handlePasswordMismatchException(PasswordMissMatchException exception) {
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.UNAUTHORIZED, exception.getMessage()),
                HttpStatus.UNAUTHORIZED
        );
    }

    @ExceptionHandler(TaskNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleTaskNotFoundException(TaskNotFoundException exception) {
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.NOT_FOUND, exception.getMessage()),
                HttpStatus.NOT_FOUND
        );
    }

    @ExceptionHandler(UnauthorizedTaskAccessException.class)
    public ResponseEntity<ErrorResponseDTO> handleUnauthorizedTaskAccessException(UnauthorizedTaskAccessException exception) {
        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.FORBIDDEN, exception.getMessage()),
                HttpStatus.FORBIDDEN
        );
    }

    // Handle DTO validation errors
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDTO> handleValidationException(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return new ResponseEntity<>(
                createErrorResponse(HttpStatus.BAD_REQUEST, message),
                HttpStatus.BAD_REQUEST
        );
    }

    // Handles unexpected exceptions
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDTO> handleUnexpectedExceptions(Exception exception){
        return new ResponseEntity<>(
          createErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong!!! unexpected error occurs!!!" + exception.getMessage()),
          HttpStatus.INTERNAL_SERVER_ERROR
        );
    }

    // Global error response mapper
    private static ErrorResponseDTO createErrorResponse(
            HttpStatus status, String message) {

        ErrorResponseDTO errorResponse = new ErrorResponseDTO();
        errorResponse.setTimestamp(LocalDateTime.now());
        errorResponse.setStatus(status.value());
        errorResponse.setError(status.getReasonPhrase());
        errorResponse.setMessage(message);

        return errorResponse;
    }
}