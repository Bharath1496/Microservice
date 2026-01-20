package com.dyashin.inventoryservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.dyashin.inventoryservice.dto.ErrorDTO; 


@ControllerAdvice
public class GlobalExceptioHandler {
	
	 @ExceptionHandler(ProductNotFoundException.class)
	    public ResponseEntity<ErrorDTO> handleProductNotFound(ProductNotFoundException ex) {
	        ErrorDTO error = new ErrorDTO(
	            "Product not found: " + ex.getMessage(),
	            HttpStatus.NOT_FOUND.value()
	        );
	        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
	    }
	 
	 @ExceptionHandler(Exception.class)
	    public ResponseEntity<ErrorDTO> handleGeneralException(Exception ex) {
	        ErrorDTO error = new ErrorDTO(
	            "Product not found: " + ex.getMessage(),
	            HttpStatus.NOT_FOUND.value()
	        );
	        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
	    }
	
}
