package com.localharvestconnect.config;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * GlobalExceptionHandler — catches unhandled server-level exceptions.
 *
 * Assessment 4 & 5 requirements: - Exception handling at server level (4 marks)
 * - Handled at lowest possible level — page-level first, server second - Any
 * unhandled exception = -5 marks - Error messages must be descriptive and
 * specific
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log
            = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 403 Forbidden — user tries to access a page they don't have permission
     * for
     *
     * @param ex
     * @param model
     * @return
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException ex, Model model) {
        model.addAttribute("errorCode", "403 — Access Denied");
        model.addAttribute("errorMessage", "You do not have permission to access this page. "
                + "Please log in with an account that has the required role (Admin, Farmer, or Buyer).");
        model.addAttribute("errorDetail", ex.getMessage());
        return "error";
    }

    /**
     * 400 Bad Request — e.g.business rule violations from EJBs (Negative
     * Prices, Empty fields)
     *
     * @param ex
     * @param model
     * @return
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleIllegalArg(IllegalArgumentException ex, Model model) {
        model.addAttribute("errorCode", "400 — Invalid Input");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorDetail", "Please check your input and try again.");
        return "error";
    }

    /**
     * 409 Conflict — e.g.insufficient stock, duplicate operations
     *
     * @param ex
     * @param model
     * @return
     */
    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleIllegalState(IllegalStateException ex, Model model) {
        model.addAttribute("errorCode", "409 — Operation Not Allowed");
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorDetail", "The operation could not be completed due to the current system state.");
        return "error";
    }

    /**
     * 400 Bad Request — Missing form data / parameters
     *
     * @param ex
     * @param model
     * @return
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleMissingParams(MissingServletRequestParameterException ex, Model model) {
        model.addAttribute("errorCode", "400 — Missing Form Data");
        model.addAttribute("errorMessage", "A required form field was left blank.");
        model.addAttribute("errorDetail", "Parameter required: " + ex.getParameterName());
        return "error";
    }

    /**
     * 413 Payload Too Large — User tried to upload an image that is too big
     *
     * @param ex
     * @param model
     * @return
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public String handleMaxSizeException(MaxUploadSizeExceededException ex, Model model) {
        model.addAttribute("errorCode", "413 — File Too Large");
        model.addAttribute("errorMessage", "The photo you tried to upload exceeds the maximum allowed size.");
        model.addAttribute("errorDetail", "Please compress the image or upload a smaller file.");
        return "error";
    }

    /**
     * 404 — Missing static resource.Suppresses favicon.ico/favicon.svg requests
     * silently.Other missing resources get a proper error page.
     *
     * @param ex
     * @param model
     * @return
     */
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoResource(NoResourceFoundException ex, Model model) {
        String path = ex.getResourcePath() != null ? ex.getResourcePath() : "";
        // Favicon — silent 404, no log noise
        if (path.contains("favicon")) {
            model.addAttribute("errorCode", "404 — Not Found");
            model.addAttribute("errorMessage", "Resource not found.");
            model.addAttribute("errorDetail", path);
            return "error";
        }
        log.warn("Static resource not found: {}", path);
        model.addAttribute("errorCode", "404 — Resource Not Found");
        model.addAttribute("errorMessage",
                "The page or resource you requested could not be found.");
        model.addAttribute("errorDetail", "Path: " + path);
        return "error";
    }

    /**
     * 500 Catch-all — any unexpected server exception
     *
     * @param ex
     * @param model
     * @return
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleGeneral(Exception ex, Model model) {
        log.error("Unhandled exception caught by GlobalExceptionHandler", ex);
        model.addAttribute("errorCode", "500 — Internal Server Error");
        // Shows real error — change to "Our team has been notified" for production
        model.addAttribute("errorMessage",
                ex.getClass().getSimpleName() + ": " + ex.getMessage());
        model.addAttribute("errorDetail",
                "Check the Tomcat logs for the full stack trace.");
        return "error";
    }

}
