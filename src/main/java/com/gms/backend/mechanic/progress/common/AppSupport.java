package com.gms.backend.mechanic.progress.common;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.*;
// import org.springframework.web.servlet.config.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.HashMap;
import java.util.Map;

@Configuration
@RestControllerAdvice
public class AppSupport {
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<?> handleRuntime(RuntimeException ex) {
        return ResponseEntity.badRequest()
                .body(errorBody(400, ex));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleAll(Exception ex) {
        ex.printStackTrace();
        return ResponseEntity.status(500)
                .body(errorBody(500, ex));
    }

    private Map<String, Object> errorBody(int status, Exception ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("status", status);
        body.put("error", ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName());
        body.put("exception", ex.getClass().getSimpleName());
        return body;
    }
}

