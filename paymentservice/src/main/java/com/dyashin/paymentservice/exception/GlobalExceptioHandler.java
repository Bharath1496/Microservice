package com.dyashin.paymentservice.exception;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.dyashin.paymentservice.dto.ErrorDTO;

import lombok.extern.log4j.Log4j2;


@ControllerAdvice
@Log4j2
public class GlobalExceptioHandler {
	
	@ExceptionHandler(PaymentProcessingException.class)
	public ResponseEntity<ErrorDTO> handleProcessingException(PaymentProcessingException ex) {
		String traceId = UUID.randomUUID().toString();
		log.error("TraceId={} | Payment Processing Error | Message={}", traceId, ex.getMessage(), ex);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(new ErrorDTO(traceId, ex.getMessage()));
	}

	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorDTO> handleGeneralException(Exception ex) {
		String traceId = UUID.randomUUID().toString();
		log.error("TraceId={} | Unexpected Error | Message={}", traceId, ex.getMessage(), ex);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body(new ErrorDTO(traceId, "An unexpected error occurred."));
	}
}