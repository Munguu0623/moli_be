package com.example.moli_be.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseDTO<T> {
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private T data;
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String message;
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private HttpStatus status;
    
    public static <T> ResponseDTO<T> success(T data, String message) {
        return ResponseDTO.<T>builder()
                .data(data)
                .message(message)
                .status(HttpStatus.OK)
                .build();
    }
    
    public static <T> ResponseDTO<T> success(T data) {
        return success(data, null);
    }
    
    public static <T> ResponseDTO<T> success(String message) {
        return success(null, message);
    }
}
