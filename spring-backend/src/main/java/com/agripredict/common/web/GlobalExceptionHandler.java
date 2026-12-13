package com.agripredict.common.web;

import com.agripredict.auth.exception.EmailAlreadyExistsException;
import com.agripredict.auth.exception.PhoneAlreadyExistsException;
import com.agripredict.auth.exception.PhoneNumberInvalidException;
import com.agripredict.farmer.exception.CropNotActiveException;
import com.agripredict.farmer.exception.CropNotFoundException;
import com.agripredict.farmer.exception.CropVarietyMismatchException;
import com.agripredict.farmer.exception.FarmArchivedException;
import com.agripredict.farmer.exception.FarmNotFoundException;
import com.agripredict.farmer.exception.FarmerProfileNotActiveException;
import com.agripredict.farmer.exception.FarmerProfileNotFoundException;
import com.agripredict.farmer.exception.PredictionConflictException;
import com.agripredict.farmer.exception.TownshipNotActiveException;
import com.agripredict.farmer.exception.TownshipNotFoundException;
import com.agripredict.guide.exception.CropGuideNotFoundException;
import com.agripredict.guide.exception.CropGuideValidationException;
import com.agripredict.location.exception.RegionNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Request validation failed");
        problem.setTitle("Validation failed");

        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        problem.setProperty("errors", errors);
        return problem;
    }

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ProblemDetail handleEmailAlreadyExists(EmailAlreadyExistsException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Email already registered");
        return problem;
    }

    @ExceptionHandler(PhoneAlreadyExistsException.class)
    public ProblemDetail handlePhoneAlreadyExists(PhoneAlreadyExistsException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Phone number already registered");
        return problem;
    }

    @ExceptionHandler(PhoneNumberInvalidException.class)
    public ProblemDetail handleInvalidPhone(PhoneNumberInvalidException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid phone number");
        return problem;
    }

    @ExceptionHandler(AuthenticationException.class)
    public ProblemDetail handleAuthenticationException(AuthenticationException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED, "Invalid phone number or password");
        problem.setTitle("Unauthorized");
        return problem;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableBody(HttpMessageNotReadableException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Malformed request body");
        problem.setTitle("Bad request");
        return problem;
    }

    @ExceptionHandler(FarmNotFoundException.class)
    public ProblemDetail handleFarmNotFound(FarmNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Farm not found");
        return problem;
    }

    @ExceptionHandler(CropNotFoundException.class)
    public ProblemDetail handleCropNotFound(CropNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Crop not found");
        return problem;
    }

    @ExceptionHandler(CropNotActiveException.class)
    public ProblemDetail handleCropNotActive(CropNotActiveException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Crop not active");
        return problem;
    }

    @ExceptionHandler(CropVarietyMismatchException.class)
    public ProblemDetail handleCropVarietyMismatch(CropVarietyMismatchException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Crop variety mismatch");
        return problem;
    }

    @ExceptionHandler(SecurityException.class)
    public ProblemDetail handleSecurityException(SecurityException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.FORBIDDEN, ex.getMessage());
        problem.setTitle("Forbidden");
        return problem;
    }

    @ExceptionHandler(FarmerProfileNotActiveException.class)
    public ProblemDetail handleFarmerProfileNotActive(FarmerProfileNotActiveException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Farmer profile is not active");
        return problem;
    }

    @ExceptionHandler(TownshipNotActiveException.class)
    public ProblemDetail handleTownshipNotActive(TownshipNotActiveException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Township not active");
        return problem;
    }

    @ExceptionHandler(FarmArchivedException.class)
    public ProblemDetail handleFarmArchived(FarmArchivedException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Farm is archived");
        return problem;
    }

    @ExceptionHandler(FarmerProfileNotFoundException.class)
    public ProblemDetail handleFarmerProfileNotFound(FarmerProfileNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Farmer profile not found");
        return problem;
    }

    @ExceptionHandler(TownshipNotFoundException.class)
    public ProblemDetail handleTownshipNotFound(TownshipNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Township not found");
        return problem;
    }

    @ExceptionHandler(PredictionConflictException.class)
    public ProblemDetail handlePredictionConflict(PredictionConflictException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Prediction conflict");
        return problem;
    }

    @ExceptionHandler(CropGuideNotFoundException.class)
    public ProblemDetail handleCropGuideNotFound(CropGuideNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Crop guide not found");
        return problem;
    }

    @ExceptionHandler(RegionNotFoundException.class)
    public ProblemDetail handleRegionNotFound(RegionNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Region not found");
        return problem;
    }

    @ExceptionHandler(CropGuideValidationException.class)
    public ProblemDetail handleCropGuideValidation(CropGuideValidationException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, ex.getMessage());
        problem.setTitle("Invalid crop guide request");
        return problem;
    }
}

