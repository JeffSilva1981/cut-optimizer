package com.cutoptimizer.controller.handler;

import com.cutoptimizer.service.exceptions.EmailAlreadyInUseException;
import com.cutoptimizer.service.exceptions.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailAlreadyInUseException.class)
    public ResponseEntity<ProblemDetail> handleEmailAlreadyInUse (
            EmailAlreadyInUseException exception){

        HttpStatus status = HttpStatus.CONFLICT;
        ProblemDetail error = ProblemDetail.forStatusAndDetail(status, exception.getMessage());

        return ResponseEntity.status(status).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handlerValidation(
            MethodArgumentNotValidException exception){

        Map<String, String> fields = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                fields.putIfAbsent(error.getField(), error.getDefaultMessage()));

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST,
                "Verifique os campos do cadastro."
        );

        problem.setProperty("fields", fields);

        return ResponseEntity.badRequest().body(problem);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ProblemDetail> handleBadCredentials(BadCredentialsException exception){

        HttpStatus status = HttpStatus.UNAUTHORIZED;

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                status, "E-mail ou senha inválidos."
        );

        return ResponseEntity.status(status).body(problem);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleUserNotFound(UserNotFoundException exception){

        HttpStatus status = HttpStatus.NOT_FOUND;

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                status, exception.getMessage()
        );

        return ResponseEntity.status(status).body(problem);
    }
}
