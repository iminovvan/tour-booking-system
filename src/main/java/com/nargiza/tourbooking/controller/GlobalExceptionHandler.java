package com.nargiza.tourbooking.controller;

import com.nargiza.tourbooking.db.ConnectionPoolException;
import com.nargiza.tourbooking.exception.AccessDeniedException;
import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.ServiceException;
import com.nargiza.tourbooking.exception.UnauthorizedException;
import com.nargiza.tourbooking.exception.ValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.NoHandlerFoundException;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(NotFoundException exception, Model model) {
        logger.warn("Resource not found: {}", exception.getMessage());
        return errorPage(model, "404", exception.getMessage());
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleUnknownPage(NoHandlerFoundException exception, Model model) {
        logger.warn("Page not found: {} {}", exception.getHttpMethod(), exception.getRequestURL());
        return errorPage(model, "404", "The page you requested could not be found.");
    }

    @ExceptionHandler(ValidationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleValidation(ValidationException exception, Model model) {
        logger.warn("Invalid request: {}", exception.getMessage());
        return errorPage(model, "400", exception.getMessage());
    }

    @ExceptionHandler({ BindException.class, MethodArgumentNotValidException.class,
            MethodArgumentTypeMismatchException.class })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleInvalidRequest(Exception exception, Model model) {
        logger.warn("Request could not be read: {}", exception.getMessage());
        return errorPage(model, "400", "Please check the submitted information and try again.");
    }

    @ExceptionHandler({ AccessDeniedException.class, org.springframework.security.access.AccessDeniedException.class })
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(Exception exception, Model model) {
        logger.warn("Access denied: {}", exception.getMessage());
        return errorPage(model, "403", "You do not have permission to perform this action.");
    }

    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public String handleUnauthorized(UnauthorizedException exception, Model model) {
        logger.warn("Authentication problem: {}", exception.getMessage());
        return errorPage(model, "401", "Please log in and try again.");
    }

    @ExceptionHandler({ DaoException.class, ConnectionPoolException.class, ServiceException.class })
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleApplicationFailure(RuntimeException exception, Model model) {
        logger.error("Application failure", exception);
        return errorPage(model, "500", "Something went wrong. Please try again later.");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnexpected(Exception exception, Model model) {
        logger.error("Unexpected application error", exception);
        return errorPage(model, "500", "Something went wrong. Please try again later.");
    }

    private String errorPage(Model model, String status, String message) {
        model.addAttribute("status", status);
        model.addAttribute("message", message);
        return "error/" + status;
    }
}
