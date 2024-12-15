package be.kdg.integration3.presentation;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;

@ControllerAdvice
public class ErrorController {

    @RequestMapping("/error")
    public String handleError(Model model) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String message = "An unexpected error occurred.";

        // Add the error details to the model
        model.addAttribute("status", status.value());
        model.addAttribute("message", message);

        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleException(Exception exception, Model model) {
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String message = exception.getMessage() != null ? exception.getMessage() : "An unexpected error occurred.";

        // Add the exception details to the model
        model.addAttribute("status", status.value());
        model.addAttribute("message", message);

        return "error";
    }
}
