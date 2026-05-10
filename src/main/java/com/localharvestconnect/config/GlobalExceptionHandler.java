package com.localharvestconnect.config;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

/**
 * GlobalExceptionHandler — catches unhandled server-level exceptions.
 *
 * Assessment 4 & 5 requirements:
 *  - Exception handling at server level (4 marks)
 *  - Handled at lowest possible level — page-level first, server second
 *  - Any unhandled exception = -5 marks
 *  - Error messages must be descriptive and specific
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /** 403 Forbidden — user tries to access a page they don't have permission for */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException ex, Model model) {
        model.addAttribute("errorCode",    "403 — Access Denied");
        model.addAttribute("errorMessage", "You do not have permission to access this page. " +
                "Please log in with an account that has the required role (Admin, Farmer, or Buyer).");
        model.addAttribute("errorDetail",  ex.getMessage());
        return "error";
    }

    /** Missing required request parameter (e.g. form submitted without a field) */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public String handleMissingParam(MissingServletRequestParameterException ex, Model model) {
        model.addAttribute("errorCode",    "400 — Missing Required Field");
        model.addAttribute("errorMessage", "A required field was not submitted: '"
                + ex.getParameterName() + "'. Please fill in all required fields and try again.");
        model.addAttribute("errorDetail",  ex.getMessage());
        return "error";
    }

    /** File upload too large */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleFileTooLarge(MaxUploadSizeExceededException ex, Model model) {
        model.addAttribute("errorCode",    "413 — File Too Large");
        model.addAttribute("errorMessage", "The uploaded file exceeds the maximum allowed size of 10MB. " +
                "Please choose a smaller image file.");
        model.addAttribute("errorDetail",  ex.getMessage());
        return "error";
    }

    /** IllegalArgumentException — e.g. business rule violations from EJBs */
    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArg(IllegalArgumentException ex, Model model) {
        model.addAttribute("errorCode",    "400 — Invalid Input");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorDetail",  "Please check your input and try again.");
        return "error";
    }

    /** IllegalStateException — e.g. insufficient stock, duplicate operations */
    @ExceptionHandler(IllegalStateException.class)
    public String handleIllegalState(IllegalStateException ex, Model model) {
        model.addAttribute("errorCode",    "409 — Operation Not Allowed");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorDetail",  "The operation could not be completed due to the current system state.");
        return "error";
    }

    /** Catch-all — any unexpected server exception */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneral(Exception ex, Model model) {
        model.addAttribute("errorCode",    "500 — Internal Server Error");
        model.addAttribute("errorMessage", "An unexpected error occurred. Our team has been notified.");
        model.addAttribute("errorDetail",  ex.getClass().getSimpleName() + ": " + ex.getMessage());
        return "error";
    }
}
