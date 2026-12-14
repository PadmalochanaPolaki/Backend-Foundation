package com.project.task.exception;

import com.project.task.dto.ErrorMsgDto;
import com.project.task.dto.ResponseDto;
import com.project.task.utils.Constants;
import lombok.NonNull;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.databind.exc.InvalidFormatException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<@NonNull ResponseDto<Void>> handleValidation(
            MethodArgumentNotValidException ex) {

        List<ErrorMsgDto> errorMsgs = new ArrayList<>();

        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errorMsgs.add(new ErrorMsgDto(
                    Constants.ERROR,
                    error.getDefaultMessage()
            ));

        });

        return ResponseEntity.badRequest()
                .body(ResponseDto.failure("Failed In Validation", errorMsgs));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity< @NonNull ResponseDto<Void>> handleInvalidRequest(
            HttpMessageNotReadableException ex) {

        if (ex.getCause() instanceof InvalidFormatException exception) {

            if (exception.getTargetType().isEnum()) {

                String allowedValues = Arrays.stream(
                                exception.getTargetType().getEnumConstants())
                        .map(value -> ((Enum<?>) value).name())
                        .collect(Collectors.joining(", "));

                String message = "Invalid "
                        + exception.getTargetType().getSimpleName()
                        + ". Allowed values: " + allowedValues;

                return ResponseEntity.badRequest()
                        .body(ResponseDto.failure(
                                "Validation failed",
                                List.of(new ErrorMsgDto("ERROR", message))
                        ));
            }
        }

        return ResponseEntity.badRequest()
                .body(ResponseDto.failure(
                        "Invalid request",
                        List.of(new ErrorMsgDto(
                                Constants.ERROR,
                                "Request contains invalid data"
                        ))
                ));
    }

}
