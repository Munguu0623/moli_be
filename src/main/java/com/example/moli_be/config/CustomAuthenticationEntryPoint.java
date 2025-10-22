package com.example.moli_be.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.moli_be.common.dto.ResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

import java.io.IOException;

@Slf4j
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        ResponseDTO responseDTO = new ResponseDTO();
        responseDTO.setStatus(HttpStatus.UNAUTHORIZED);

        if (authException instanceof BadCredentialsException) {
            responseDTO.setMessage("Invalid username or password");
        } else {
            responseDTO.setMessage(authException.getMessage());
        }
        response.getWriter().write(objectMapper.writeValueAsString(responseDTO));
    }
}
