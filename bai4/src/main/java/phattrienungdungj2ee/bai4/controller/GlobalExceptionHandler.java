package phattrienungdungj2ee.bai4.controller;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public String handleException(Exception ex, Model model) {
        ex.printStackTrace();
        model.addAttribute("message", ex.getMessage() != null ? ex.getMessage() : "Đã xảy ra lỗi không mong muốn.");
        return "error";
    }
}
