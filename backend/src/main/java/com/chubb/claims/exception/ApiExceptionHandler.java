
package com.chubb.claims.exception;

import com.chubb.claims.dto.ApiDtos.MessageResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

@RestControllerAdvice
public class ApiExceptionHandler {

 // Resource not found
 @ExceptionHandler(NoSuchElementException.class)
 public ResponseEntity<MessageResponse> notFound(Exception ex) {
  return ResponseEntity
          .status(HttpStatus.NOT_FOUND)
          .body(new MessageResponse(ex.getMessage()));
 }

 // Invalid business request
 @ExceptionHandler(IllegalArgumentException.class)
 public ResponseEntity<MessageResponse> badRequest(Exception ex) {
  return ResponseEntity
          .badRequest()
          .body(new MessageResponse(ex.getMessage()));
 }

 // Invalid state transition
 @ExceptionHandler(IllegalStateException.class)
 public ResponseEntity<MessageResponse> conflict(Exception ex) {
  return ResponseEntity
          .status(HttpStatus.CONFLICT)
          .body(new MessageResponse(ex.getMessage()));
 }

 // Authenticated user does not have permission
 @ExceptionHandler(AccessDeniedException.class)
 public ResponseEntity<MessageResponse> forbidden(Exception ex) {
  return ResponseEntity
          .status(HttpStatus.FORBIDDEN)
          .body(new MessageResponse("You do not have permission to perform this action"));
 }

 // Request validation errors
 @ExceptionHandler(MethodArgumentNotValidException.class)
 public ResponseEntity<MessageResponse> invalid(
         MethodArgumentNotValidException ex) {

  String message = ex.getBindingResult()
          .getFieldErrors()
          .stream()
          .map(error -> error.getField() + ": "
                  + error.getDefaultMessage())
          .findFirst()
          .orElse("Invalid request");

  return ResponseEntity
          .badRequest()
          .body(new MessageResponse(message));
 }

 // Invalid JSON, enum values, or date formats
 @ExceptionHandler(HttpMessageNotReadableException.class)
 public ResponseEntity<MessageResponse> unreadable(
         HttpMessageNotReadableException ex) {

  return ResponseEntity
          .badRequest()
          .body(new MessageResponse(
                  "Invalid request body. Check JSON fields and data formats."));
 }
}
