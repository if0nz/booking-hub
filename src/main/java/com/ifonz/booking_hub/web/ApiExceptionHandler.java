package com.ifonz.booking_hub.web;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.ifonz.booking_hub.booking.BookingAlreadyCancelledException;
import com.ifonz.booking_hub.booking.BookingConflictException;
import com.ifonz.booking_hub.booking.BookingNotFoundException;
import com.ifonz.booking_hub.room.DuplicateRoomNameException;
import com.ifonz.booking_hub.room.RoomNotFoundException;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {

        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }

        ProblemDetail problem = ex.getBody();
        problem.setProperty("errors", errors);
        return handleExceptionInternal(ex, problem, headers, status, request);
    }
    
    @ExceptionHandler(DuplicateRoomNameException.class)
    public ProblemDetail exceptionHandler(DuplicateRoomNameException ex) {
    	return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }
    
    @ExceptionHandler(RoomNotFoundException.class)
    public ProblemDetail exceptionHandler(RoomNotFoundException ex) {
    	return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }
    
    @ExceptionHandler(BookingConflictException.class)
    public ProblemDetail exceptionHandler(BookingConflictException ex) {
    	return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }
    
    @ExceptionHandler(BookingNotFoundException.class)
    public ProblemDetail exceptionHandler(BookingNotFoundException ex) {
    	return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }
    
    @ExceptionHandler(BookingAlreadyCancelledException.class)
    public ProblemDetail exceptionHandler(BookingAlreadyCancelledException ex) {
    	return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }
    
}
