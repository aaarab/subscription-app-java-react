package com.carrefour.kata.web.rest.errors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.ConcurrencyFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.NativeWebRequest;

class ExceptionTranslatorTest {

    private ExceptionTranslator translator;
    private NativeWebRequest request;

    @BeforeEach
    void setup() {
        translator = new ExceptionTranslator();
        ReflectionTestUtils.setField(translator, "problemBaseUrl", "http://localhost");
        request = mock(NativeWebRequest.class);
    }

    @Test
    void testHandleEntityNotFoundException() {
        EntityNotFoundException ex = new EntityNotFoundException("Foo", "1");
        ProblemDetail problem = translator.handleEntityNotFoundException(ex);
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(problem.getTitle()).isEqualTo("Resource Not Found");
    }

    @Test
    void testHandleUsernameAlreadyUsedException() {
        UsernameAlreadyUsedException ex = new UsernameAlreadyUsedException();
        ProblemDetail problem = translator.handleUsernameAlreadyUsedException(ex, request);
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getTitle()).isEqualTo("Login name already used!");
    }

    @Test
    void testHandleEmailAlreadyUsedException() {
        EmailAlreadyUsedException ex = new EmailAlreadyUsedException();
        ProblemDetail problem = translator.handleEmailAlreadyUsedException(ex, request);
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getTitle()).isEqualTo("Email is already in use!");
    }

    @Test
    void testHandleConcurrencyFailure() {
        ConcurrencyFailureException ex = new ConcurrencyFailureException("test");
        ProblemDetail problem = translator.handleConcurrencyFailure(ex, request);
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(problem.getTitle()).isEqualTo("Concurrency failure");
    }

    @Test
    void testHandleIllegalArgumentException() {
        IllegalArgumentException ex = new IllegalArgumentException("test");
        ProblemDetail problem = translator.handleIllegalArgumentException(ex, request);
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getTitle()).isEqualTo("Illegal Argument");
    }

    @Test
    void testHandleAccountPendingActivationException() {
        AccountPendingActivationException ex = new AccountPendingActivationException();
        ResponseEntity<ProblemDetail> response = translator.handleAccountPendingActivationException(ex, request);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getTitle()).isEqualTo("Account pending activation");
    }

    @Test
    void testHandleMethodArgumentNotValid() {
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("objectName", "field", "defaultMessage");
        when(bindingResult.getFieldErrors()).thenReturn(List.of(fieldError));

        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, bindingResult);

        ResponseEntity<Object> response = translator.handleMethodArgumentNotValid(
            ex,
            new HttpHeaders(),
            HttpStatus.BAD_REQUEST,
            request
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isInstanceOf(ProblemDetail.class);
        ProblemDetail body = (ProblemDetail) response.getBody();
        assertThat(body.getProperties()).containsKey("fieldErrors");
    }
}
