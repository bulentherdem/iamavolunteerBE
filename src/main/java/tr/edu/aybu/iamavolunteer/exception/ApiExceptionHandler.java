package tr.edu.aybu.iamavolunteer.exception;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(value = {ApiRequestException.class})
	public ResponseEntity<Object> handleApiException(ApiRequestException ex){
		
		HttpStatus badRequest = HttpStatus.BAD_REQUEST;
		
		ApiException apiException = new ApiException( ex.getMessage(), 
													  ex, 
													  badRequest, 
													  ZonedDateTime.now(ZoneId.of("Asia/Istanbul")));
		
		return new ResponseEntity<>(apiException, badRequest); 
	}
	
}
