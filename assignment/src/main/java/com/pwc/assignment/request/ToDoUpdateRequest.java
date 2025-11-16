package com.pwc.assignment.request;

import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
public class ToDoUpdateRequest {
    private String title;
    private String content;
    private LocalDate dueDate;
    private Integer priority;
    private List<String> tagNames;
}
