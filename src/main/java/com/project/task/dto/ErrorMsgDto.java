package com.project.task.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ErrorMsgDto {

    private String msgType;
    private String msgDisplay;
}