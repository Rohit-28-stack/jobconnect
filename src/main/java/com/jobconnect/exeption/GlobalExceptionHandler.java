package com.jobconnect.exeption;

import com.jobconnect.dto.ApiErrorResponce;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;


@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiErrorResponce>NotFound(ResourceNotFoundException ex,
                                                    HttpServletRequest request){
        return buildResponce(HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request.getRequestURI(),
                null);
    }
    @ExceptionHandler(BadRequestException.class)
    public  ResponseEntity<ApiErrorResponce>handleBadRequest(BadRequestException ex,
                                                             HttpServletRequest request){
        return buildResponce(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                request.getRequestURI(),
                null
        );
    }
    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApiErrorResponce> handleForbidden(
            ForbiddenException ex,
            HttpServletRequest request) {
        return buildResponce(
                HttpStatus.FORBIDDEN,
                ex.getMessage(),
                request.getRequestURI(),
                null
        );
    }
    @ExceptionHandler({ConflictException.class,
            DataIntegrityViolationException.class})
    public ResponseEntity<ApiErrorResponce>handleConflict(Exception ex,HttpServletRequest request){
        String message = ex instanceof ConflictException
                ? ex.getMessage()
                : "The requested operation conflicts with existing data";
        return buildResponce(
                HttpStatus.CONFLICT,
                message,
                request.getRequestURI(),
                null
        );
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponce>handlevalidationerrors( MethodArgumentNotValidException ex,
                                                                   HttpServletRequest request){
        Map<String, String> errors = new LinkedHashMap<>();

        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );

        return buildResponce(
                HttpStatus.BAD_REQUEST,
                "Validation failed",
                request.getRequestURI(),
                errors
        );
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponce> handleInvalidJson(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {

        return buildResponce(
                HttpStatus.BAD_REQUEST,
                "Invalid request body or value",
                request.getRequestURI(),
                null
        );
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponce> handleUnexpectedException(
            Exception ex,
            HttpServletRequest request) {

        log.error(
                "Unexpected error occurred for request: {}",
                request.getRequestURI(),
                ex
        );

        return buildResponce(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred. Please try again later.",
                request.getRequestURI(),
                null
        );
    }

    private  ResponseEntity<ApiErrorResponce>buildResponce(HttpStatus status,
                                                           String message,
                                                           String path,Map<String,String>validationErrors){
        ApiErrorResponce responce=new ApiErrorResponce(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,path,validationErrors
        );
        return   ResponseEntity.status(status).body(responce);

    }
}
