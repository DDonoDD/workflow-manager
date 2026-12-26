package it.workflowmanager.exception;

import java.time.LocalDateTime;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import it.workflowmanager.dto.ErrorResponseDTO;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDTO handleValidationErrors(
            MethodArgumentNotValidException ex) {

        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Dati inseriti non validi.");

        return new ErrorResponseDTO(
                400,
                "Bad Request",
                message,
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponseDTO handleBadCredentials() {
        return new ErrorResponseDTO(
                401, "Unauthorized", "Email o password non valide.", LocalDateTime.now()
        );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDTO handleInvalidBody() {
        return new ErrorResponseDTO(
                400, "Bad Request", "Corpo della richiesta mancante o non valido.",
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDTO handleMissingParameter(MissingServletRequestParameterException ex) {
        return new ErrorResponseDTO(
                400, "Bad Request", "Il parametro " + ex.getParameterName() + " è obbligatorio.",
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDTO handleInvalidParameter(MethodArgumentTypeMismatchException ex) {
        return new ErrorResponseDTO(
                400, "Bad Request", "Valore non valido per il parametro " + ex.getName() + ".",
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponseDTO handleResourceNotFound(
            ResourceNotFoundException ex) {

        return new ErrorResponseDTO(
                404,
                "Not Found",
                ex.getMessage(),
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponseDTO handleIllegalArgument(
            IllegalArgumentException ex) {

        return new ErrorResponseDTO(
                400,
                "Bad Request",
                ex.getMessage(),
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponseDTO handleIllegalState(
            IllegalStateException ex) {

        return new ErrorResponseDTO(
                409,
                "Conflict",
                ex.getMessage(),
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public ErrorResponseDTO handleAccessDenied(
            AccessDeniedException ex) {

        return new ErrorResponseDTO(
                403,
                "Forbidden",
                ex.getMessage(),
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponseDTO handleDataIntegrityViolation(
            DataIntegrityViolationException ex) {

        return new ErrorResponseDTO(
                409,
                "Conflict",
                "Operazione non consentita: la risorsa è collegata ad altri dati del sistema.",
                LocalDateTime.now()
        );
    }

    @ExceptionHandler(ExternalApiException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ErrorResponseDTO handleExternalApiError(
            ExternalApiException ex) {

        return new ErrorResponseDTO(
                502,
                "Bad Gateway",
                ex.getMessage(),
                LocalDateTime.now()
        );
    }
}