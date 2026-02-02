package com.example.todo.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(TodoNotFoundException.class)
  public ModelAndView handleTodoNotFound(TodoNotFoundException ex, HttpServletRequest request) {
    logger.warn("Todo not found: {}", ex.getMessage());
    ModelAndView mav = new ModelAndView("error/404");
    mav.setStatus(HttpStatus.NOT_FOUND);
    mav.addObject("path", request.getRequestURI());
    return mav;
  }

  @ExceptionHandler(ResponseStatusException.class)
  public ModelAndView handleResponseStatus(ResponseStatusException ex, HttpServletRequest request) {
    if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
      ModelAndView mav = new ModelAndView("error/404");
      mav.setStatus(HttpStatus.NOT_FOUND);
      mav.addObject("path", request.getRequestURI());
      return mav;
    }
    if (ex.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR) {
      ModelAndView mav = new ModelAndView("error/500");
      mav.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
      mav.addObject("path", request.getRequestURI());
      return mav;
    }
    logger.warn("ResponseStatusException: {}", ex.getMessage());
    ModelAndView mav = new ModelAndView("error/500");
    mav.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
    mav.addObject("path", request.getRequestURI());
    return mav;
  }

  @ExceptionHandler(Exception.class)
  public ModelAndView handleException(Exception ex, HttpServletRequest request) {
    logger.error("Unexpected error", ex);
    ModelAndView mav = new ModelAndView("error/500");
    mav.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
    mav.addObject("path", request.getRequestURI());
    return mav;
  }
}