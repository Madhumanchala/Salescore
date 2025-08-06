package com.comunus.salesCore.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.comunus.salesCore.constants.Constants;
import com.comunus.salesCore.exception.EmailIdNotFound;
import com.comunus.salesCore.exception.OtpNotFound;
import com.comunus.salesCore.model.APIErrorModel;
import com.comunus.salesCore.model.InvalidOtpException;
import com.comunus.salesCore.utility.AppUtility;

import lombok.extern.log4j.Log4j2;

@RestController
@ControllerAdvice
@SuppressWarnings("all")
@Log4j2
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	@Override
	public ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers,
			HttpStatus status, WebRequest request) {
		List<String> details = new ArrayList<String>();
		details = ex.getFieldErrors().stream().map(e1 -> e1.getField() + " : " + e1.getDefaultMessage())
				.collect(Collectors.toList());

		Map<String, String> fieldErrors = ex.getFieldErrors().stream()
				.collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));

		for (String detail : details) {
			log.info(detail);
			APIErrorModel apiError = AppUtility.getApiErrorModel(status.BAD_REQUEST.toString(), detail);
//			return new ResponseEntity<>(apiError,HttpStatus.BAD_REQUEST);
		}
		return new ResponseEntity<>(new APIErrorModel(Constants.API_ERROR_CODE, "", null, fieldErrors),
				HttpStatus.BAD_REQUEST);

	}

//    @ExceptionHandler(value
//            = NoSuchProductExistsException.class)
//    @ResponseStatus(HttpStatus.NOT_FOUND)
//    public @ResponseBody APIErrorModel
//    handleException(NoSuchProductExistsException ex)
//    {
//        return AppUtility.getApiErrorModel(HttpStatus.NOT_FOUND.toString(), ex.getMessage());
//    }

//    @ExceptionHandler(value
//            = BadSchemaException.class)
//    @ResponseStatus(HttpStatus.BAD_REQUEST)
//    public @ResponseBody APIErrorModel
//    handleException(BadSchemaException ex)
//    {
//        return AppUtility.getApiErrorModel(HttpStatus.BAD_REQUEST.toString(), ex.getMessage());
//    }
	@ExceptionHandler(value = AccessDeniedException.class)
	@ResponseStatus(HttpStatus.UNAUTHORIZED)
	public @ResponseBody APIErrorModel handleException(AccessDeniedException ex) {
		return AppUtility.getApiErrorModel(HttpStatus.UNAUTHORIZED.toString(), ex.getMessage());
	}

	@ExceptionHandler(value = Exception.class)
	@ResponseStatus(HttpStatus.BAD_REQUEST)
	public @ResponseBody APIErrorModel handleException(Exception ex) {
		log.error(HttpStatus.BAD_REQUEST.toString());
		log.error(ex.getMessage());
		for (StackTraceElement e : ex.getStackTrace()) {
			log.error(e.toString());
			;
		}

		return AppUtility.getApiErrorModel(HttpStatus.BAD_REQUEST.toString(), "");
	}

	@ExceptionHandler(value = CustomException.class)
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public @ResponseBody APIErrorModel customException(Exception ex) {
		return AppUtility.getApiErrorModel(HttpStatus.INTERNAL_SERVER_ERROR.toString(), ex.getMessage());
	}

	@ExceptionHandler(value = EmailIdNotFound.class)
	@ResponseStatus(HttpStatus.OK)
	public @ResponseBody APIErrorModel EmailIdNotFound(Exception ex) {
		return AppUtility.getApiErrorModel("1000", ex.getMessage());
	}
	
	@ExceptionHandler(value = InvalidOTPID.class)
	@ResponseStatus(HttpStatus.OK)
	public @ResponseBody APIErrorModel InvalidOTP(Exception ex) {
		return AppUtility.getApiErrorModel("1100", ex.getMessage());
	}
	
	@ExceptionHandler(value = InvalidOtpException.class)
	@ResponseStatus(HttpStatus.OK)
	public @ResponseBody APIErrorModel InvalidOtpException(Exception ex) {
		return AppUtility.getApiErrorModel("1200", ex.getMessage());
	}

}