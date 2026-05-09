package com.localharvestconnect.config;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException ex, Model model) {
        model.addAttribute("errorCode", "403 - Access Denied");
        model.addAttribute("errorMessage",
                "You do not have permission to access this page. Please sign in with the correct role.");
        model.addAttribute("errorDetail", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public String handleMissingParam(MissingServletRequestParameterException ex, Model model) {
        model.addAttribute("errorCode", "400 - Missing Required Field");
        model.addAttribute("errorMessage",
                "A required field was not submitted: '" + ex.getParameterName() + "'.");
        model.addAttribute("errorDetail", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleFileTooLarge(MaxUploadSizeExceededException ex, Model model) {
        model.addAttribute("errorCode", "413 - File Too Large");
        model.addAttribute("errorMessage",
                "The uploaded file exceeds the maximum allowed size of 10MB. Please choose a smaller file.");
        model.addAttribute("errorDetail", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NoResourceFoundException ex, Model model) {
        model.addAttribute("errorCode", "404 - Page Not Found");
        model.addAttribute("errorMessage", "The page or file you requested could not be found.");
        model.addAttribute("errorDetail", ex.getMessage());
        return "error";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArg(IllegalArgumentException ex, Model model) {
        model.addAttribute("errorCode", "400 - Invalid Input");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorDetail", "Please check your input and try again.");
        return "error";
    }

    @ExceptionHandler(IllegalStateException.class)
    public String handleIllegalState(IllegalStateException ex, Model model) {
        model.addAttribute("errorCode", "409 - Operation Not Allowed");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorDetail",
                "The operation could not be completed due to the current system state.");
        return "error";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneral(Exception ex, Model model) {
        model.addAttribute("errorCode", "500 - Internal Server Error");
        model.addAttribute("errorMessage", "An unexpected error occurred. Our team has been notified.");
        model.addAttribute("errorDetail", ex.getClass().getSimpleName() + ": " + ex.getMessage());
        return "error";
    }
}
