package com.epam.rd.autocode.assessment.appliances.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.security.Principal;
import java.util.Locale;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private static final String ERROR_VIEW = "error";

    private final MessageSource messageSource;

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(ResourceNotFoundException ex, HttpServletRequest request, Model model, Locale locale) {
        log.warn("Not found: {} (path {})", ex.getMessage(), request.getRequestURI());
        return errorPage(model, HttpStatus.NOT_FOUND, translate(ex, locale));
    }

    @ExceptionHandler({EntityInUseException.class, OrderLockedException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public String handleConflict(ApplicationException ex, HttpServletRequest request, Model model, Locale locale) {
        log.warn("Business rule violated: {} (path {})", ex.getMessage(), request.getRequestURI());
        return errorPage(model, HttpStatus.CONFLICT, translate(ex, locale));
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String handleAccessDenied(AccessDeniedException ex, HttpServletRequest request, Principal principal,
                                     Model model, Locale locale) {
        log.warn("SECURITY: access denied for user '{}' to {} {}",
                principal != null ? principal.getName() : "anonymous", request.getMethod(), request.getRequestURI());
        return errorPage(model, HttpStatus.FORBIDDEN, messageSource.getMessage("error.403", null, locale));
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingServletRequestParameterException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String handleBadRequest(Exception ex, HttpServletRequest request, Model model, Locale locale) {
        log.warn("Bad request to {}: {}", request.getRequestURI(), ex.getMessage());
        return errorPage(model, HttpStatus.BAD_REQUEST, messageSource.getMessage("error.400", null, locale));
    }

    // spring 6.1+ throws this for unknown urls, without it they ended up as 500
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNoResource(NoResourceFoundException ex, Model model, Locale locale) {
        log.debug("No resource: {}", ex.getResourcePath());
        return errorPage(model, HttpStatus.NOT_FOUND, messageSource.getMessage("error.404", null, locale));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public String handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex, HttpServletRequest request,
                                         Model model, Locale locale) {
        log.warn("Method {} not supported for {}", ex.getMethod(), request.getRequestURI());
        return errorPage(model, HttpStatus.METHOD_NOT_ALLOWED, messageSource.getMessage("error.405", null, locale));
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String handleUnexpected(Exception ex, HttpServletRequest request, Model model, Locale locale) {
        log.error("Unexpected error on {} {}", request.getMethod(), request.getRequestURI(), ex);
        return errorPage(model, HttpStatus.INTERNAL_SERVER_ERROR, messageSource.getMessage("error.500", null, locale));
    }

    private String translate(ApplicationException ex, Locale locale) {
        return messageSource.getMessage(ex.getMessageKey(), ex.getArgs(), locale);
    }

    private String errorPage(Model model, HttpStatus status, String message) {
        model.addAttribute("status", status.value());
        model.addAttribute("error", status.getReasonPhrase());
        model.addAttribute("message", message);
        return ERROR_VIEW;
    }
}
