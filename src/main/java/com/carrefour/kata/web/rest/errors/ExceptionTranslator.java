package com.carrefour.kata.web.rest.errors;

import java.net.URI;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class ExceptionTranslator extends ResponseEntityExceptionHandler {

    @Value("${application.problem-base-url}")
    private String problemBaseUrl;

    @ExceptionHandler
    public ProblemDetail handleEntityNotFoundException(EntityNotFoundException ex) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setType(URI.create(problemBaseUrl + "/entity-not-found"));
        problemDetail.setTitle("Resource Not Found");
        return problemDetail;
    }

    @ExceptionHandler
    public ProblemDetail handleUsernameAlreadyUsedException(UsernameAlreadyUsedException ex, NativeWebRequest request) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problemDetail.setType(URI.create(problemBaseUrl + "/login-already-used"));
        problemDetail.setTitle("Login name already used!");
        return problemDetail;
    }

    @ExceptionHandler
    public ProblemDetail handleEmailAlreadyUsedException(EmailAlreadyUsedException ex, NativeWebRequest request) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problemDetail.setType(URI.create(problemBaseUrl + "/email-already-used"));
        problemDetail.setTitle("Email is already in use!");
        return problemDetail;
    }

    @ExceptionHandler
    public ProblemDetail handleConcurrencyFailure(ConcurrencyFailureException ex, NativeWebRequest request) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problemDetail.setType(URI.create(problemBaseUrl + "/concurrency-failure"));
        problemDetail.setTitle("Concurrency failure");
        return problemDetail;
    }

    @ExceptionHandler
    public ProblemDetail handleIllegalArgumentException(IllegalArgumentException ex, NativeWebRequest request) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problemDetail.setType(URI.create(problemBaseUrl + "/illegal-argument"));
        problemDetail.setTitle("Illegal Argument");
        return problemDetail;
    }

    @ExceptionHandler
    public ResponseEntity<ProblemDetail> handleAccountPendingActivationException(
        AccountPendingActivationException ex,
        NativeWebRequest request
    ) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problemDetail.setType(URI.create(problemBaseUrl + "/account-pending-activation"));
        problemDetail.setTitle("Account pending activation");
        problemDetail.setProperty("message", "error.registration.pending");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
        MethodArgumentNotValidException ex,
        HttpHeaders headers,
        HttpStatusCode status,
        WebRequest request
    ) {
        // Extract specific field errors
        List<FieldErrorDTO> fieldErrors = ex
            .getBindingResult()
            .getFieldErrors()
            .stream()
            .map(f -> new FieldErrorDTO(f.getObjectName(), f.getField(), f.getDefaultMessage()))
            .toList();

        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            "Your request contains validation errors"
        );
        problem.setProperty("fieldErrors", fieldErrors); // Attach the errors to the JSON

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
    }
}
