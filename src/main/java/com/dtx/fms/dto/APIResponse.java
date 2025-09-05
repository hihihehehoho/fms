package com.dtx.fms.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class APIResponse<T> {
    
    private int status;
    private String message;
    private T data;
    private LocalDateTime timestamp;
    
    public APIResponse(int status, String message, T data) {
        this.status = status;
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }
    
    public APIResponse(HttpStatus status, String message, T data) {
        this.status = status.value();
        this.message = message;
        this.data = data;
        this.timestamp = LocalDateTime.now();
    }
    
    // Success responses
    public static <T> APIResponse<T> success(T data) {
        return new APIResponse<>(HttpStatus.OK, "Success", data);
    }
    
    public static <T> APIResponse<T> success(String message, T data) {
        return new APIResponse<>(HttpStatus.OK, message, data);
    }
    
    // Error responses
    public static <T> APIResponse<T> badRequest(String message) {
        return new APIResponse<>(HttpStatus.BAD_REQUEST, message, null);
    }
    
    public static <T> APIResponse<T> unauthorized(String message) {
        return new APIResponse<>(HttpStatus.UNAUTHORIZED, message, null);
    }
    
    public static <T> APIResponse<T> forbidden(String message) {
        return new APIResponse<>(HttpStatus.FORBIDDEN, message, null);
    }
    
    public static <T> APIResponse<T> notFound(String message) {
        return new APIResponse<>(HttpStatus.NOT_FOUND, message, null);
    }
    
    public static <T> APIResponse<T> internalServerError(String message) {
        return new APIResponse<>(HttpStatus.INTERNAL_SERVER_ERROR, message, null);
    }
    
    public static <T> APIResponse<T> error(HttpStatus status, String message) {
        return new APIResponse<>(status, message, null);
    }
}
