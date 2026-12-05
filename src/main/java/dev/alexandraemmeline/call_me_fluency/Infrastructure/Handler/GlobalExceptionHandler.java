package dev.alexandraemmeline.call_me_fluency.Infrastructure.Handler;

import dev.alexandraemmeline.call_me_fluency.Core.Exceptions.*;
import dev.alexandraemmeline.call_me_fluency.Infrastructure.Exceptions.RoleNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    //UNEXPECTED EXCEPTIONS
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(Exception ex) {
        log.error("Unexpected application error ", ex);

        ErrorResponse response = new ErrorResponse(
                false,
                "An unexpected error ocurred.",
                List.of("Internal server error"),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ErrorResponse> DomainException (DomainException ex) {

        ErrorResponse response = new ErrorResponse(
                false,
                ex.getMessage(),
                List.of(ex.getMessage()),
                LocalDateTime.now()
        );


        return ResponseEntity.badRequest()
                .body(response);
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> emailAlreadyExistsException(EmailAlreadyExistsException ex) {

        ErrorResponse response = new ErrorResponse(
                false,
                ex.getMessage(),
                List.of(ex.getMessage()),
                LocalDateTime.now()
        );

        return ResponseEntity.status(409)
                .body(response);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> userNotFoundException(UserNotFoundException ex) {

        ErrorResponse response = new ErrorResponse(
                false,
                ex.getMessage(),
                List.of(ex.getMessage()),
                LocalDateTime.now()
        );

        return ResponseEntity.status(404)
                .body(response);
    }

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ErrorResponse> invalidCredentialsException(InvalidCredentialsException ex) {

        ErrorResponse response = new ErrorResponse(
                false,
                ex.getMessage(),
                List.of(ex.getMessage()),
                LocalDateTime.now()
        );

        return ResponseEntity.status(401)
                .body(response);
    }

    @ExceptionHandler(SamePasswordException.class)
    public ResponseEntity<ErrorResponse> samePasswordException(SamePasswordException ex) {

        ErrorResponse response = new ErrorResponse(
                false,
                ex.getMessage(),
                List.of(ex.getMessage()),
                LocalDateTime.now()
        );

        return ResponseEntity.badRequest()
                .body(response);
    }

    @ExceptionHandler(RoleNotFoundException.class)
    public ResponseEntity<ErrorResponse> roleNotFoundException(RoleNotFoundException ex) {

        ErrorResponse response = new ErrorResponse(
                false,
                ex.getMessage(),
                List.of(ex.getMessage()),
                LocalDateTime.now()
        );

        return ResponseEntity.badRequest()
                .body(response);
    }

    @ExceptionHandler(AlreadyAdministratorException.class)
    public ResponseEntity<ErrorResponse> alreadyAdministratorException(AlreadyAdministratorException ex) {

        ErrorResponse response = new ErrorResponse(
                false,
                ex.getMessage(),
                List.of(ex.getMessage()),
                LocalDateTime.now()
        );

        return ResponseEntity.badRequest()
                .body(response);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> accessDeniedException(AccessDeniedException ex) {

        ErrorResponse response = new ErrorResponse(
                false,
                ex.getMessage(),
                List.of(ex.getMessage()),
                LocalDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(response);
    }


    @ExceptionHandler(DuplicatePracticeDayException.class)
    public ResponseEntity<ErrorResponse> duplicatePracticeDayException(DuplicatePracticeDayException ex) {

        ErrorResponse response = new ErrorResponse(
                false,
                ex.getMessage(),
                List.of(ex.getMessage()),
                LocalDateTime.now()
        );

        return ResponseEntity.badRequest()
                .body(response);
    }

    @ExceptionHandler(PracticeScheduleAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> practiceScheduleAlreadyExistsException(PracticeScheduleAlreadyExistsException ex) {

        ErrorResponse response = new ErrorResponse(
                false,
                ex.getMessage(),
                List.of(ex.getMessage()),
                LocalDateTime.now()
        );

        return ResponseEntity.badRequest()
                .body(response);
    }

    @ExceptionHandler(PracticeScheduleNotFoundException.class)
    public ResponseEntity<ErrorResponse> practiceScheduleNotFoundException(PracticeScheduleNotFoundException ex) {

        ErrorResponse response = new ErrorResponse(
                false,
                ex.getMessage(),
                List.of(ex.getMessage()),
                LocalDateTime.now()
        );

        return ResponseEntity.status(404)
                .body(response);
    }


    @ExceptionHandler(PracticeSessionNotFoundException.class)
    public ResponseEntity<ErrorResponse> practiceSessionNotFoundException(PracticeSessionNotFoundException ex) {

        ErrorResponse response = new ErrorResponse(
                false,
                ex.getMessage(),
                List.of(ex.getMessage()),
                LocalDateTime.now()
        );

        return ResponseEntity.status(404)
                .body(response);
    }

    @ExceptionHandler(PracticeSessionAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> practiceSessionAlreadyExistsException(PracticeSessionAlreadyExistsException ex) {

        ErrorResponse response = new ErrorResponse(
                false,
                ex.getMessage(),
                List.of(ex.getMessage()),
                LocalDateTime.now()
        );

        return ResponseEntity.badRequest()
                .body(response);
    }

}
