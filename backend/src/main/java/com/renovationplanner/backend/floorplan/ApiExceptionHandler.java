package com.renovationplanner.backend.floorplan;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(FloorPlanException.class)
    public ResponseEntity<ApiError> handleFloorPlanError(FloorPlanException exception) {
        HttpStatus status = "NOT_FOUND".equals(exception.getCode()) ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(new ApiError(exception.getCode(), exception.getField(), exception.getMessage()));
    }

    public record ApiError(String code, String field, String message) { }
}
