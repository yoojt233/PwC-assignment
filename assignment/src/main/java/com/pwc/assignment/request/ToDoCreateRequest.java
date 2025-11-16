package com.pwc.assignment.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.time.LocalDate;
import java.util.List;

@Getter
public class ToDoCreateRequest {
    @NotNull
    private String title;
    @NotNull
    private String content;
    @NotNull
    private LocalDate dueDate;
    private Integer priority;
    private List<String> tags;
    private List<String> sharedUserIds;
}
