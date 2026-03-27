package practice.controller;

import jakarta.validation.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import practice.models.error.ApiError;
import practice.models.error.NotEnoughMoneyException;
import practice.models.error.NotFoundException;

import java.time.LocalDateTime;

@RestControllerAdvice
@Slf4j
public class ErrorHandler {

    @ExceptionHandler({MethodArgumentNotValidException.class, ValidationException.class,
            MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ApiError> validationExceptionHandle(Exception e) {
        log.error("Ошибка валидации: {}", e.getMessage());
        ApiError error = ApiError.builder()
                .reason("Ошибка валидации")
                .message(e.getMessage())
                .time(LocalDateTime.now())
                .build();
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error);
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApiError> notFoundExceptionHandler(Exception e) {
        log.error("Ошибка нахождения кошелька: {}", String.valueOf(e));
        ApiError error = ApiError.builder()
                .reason("Запрашиваемый кошелек не найден")
                .message(e.getMessage())
                .time(LocalDateTime.now())
                .build();
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(error);
    }

    @ExceptionHandler(NotEnoughMoneyException.class)
    public ResponseEntity<ApiError> notEnoughMoneyExceptionHandler(Exception e) {
        log.error("Недостаточно денег на счете: {}", String.valueOf(e));
        ApiError error = ApiError.builder()
                .reason("Недостаточно денег на счете")
                .message(e.getMessage())
                .time(LocalDateTime.now())
                .build();
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(error);
    }
}
