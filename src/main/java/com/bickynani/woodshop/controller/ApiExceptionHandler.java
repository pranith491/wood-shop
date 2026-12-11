package com.bickynani.woodshop.controller;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestControllerAdvice
public class ApiExceptionHandler {
 @ExceptionHandler(MethodArgumentNotValidException.class)
 public ResponseEntity<?> validation(MethodArgumentNotValidException ex){
  String message=ex.getBindingResult().getFieldErrors().stream().findFirst().map(e->e.getField()+": "+e.getDefaultMessage()).orElse("Please check the submitted details.");
  return ResponseEntity.badRequest().body(Map.of("success",false,"message",message));
 }
 @ExceptionHandler(Exception.class)
 public ResponseEntity<?> general(Exception ex){return ResponseEntity.status(500).body(Map.of("success",false,"message","Server error. Please try again."));}
}
