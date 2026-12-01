package com.renovationplanner.backend.floorplan;

public class FloorPlanException extends RuntimeException {
    private final String code;
    private final String field;

    public FloorPlanException(String code, String field, String message) {
        super(message);
        this.code = code;
        this.field = field;
    }

    public String getCode() { return code; }
    public String getField() { return field; }
}
