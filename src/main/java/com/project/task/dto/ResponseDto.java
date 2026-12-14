package com.project.task.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResponseDto <T> {
    private boolean success;
    private String message;
    private T data;
    private List<ErrorMsgDto> errorMsgs;



    public static <T> ResponseDto<T> success(String message, T data) {
        return new ResponseDto<>(true, message, data,null);
    }

//    public static <T> ResponseDto<T> failure(String message) {
//        return new ResponseDto<>(false, message, null,null);
//    }

    public static <T> ResponseDto<T> failure(
            String message, List<ErrorMsgDto> errorMsgs) {

        return new ResponseDto<>(false, message, null, errorMsgs);
    }
}
