package com.pwc.assignment.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class ToDoCreateDto {
    private String title;
    private String content;
    private LocalDate dueDate;
    private Integer priority;
    private List<String> tags;
    private List<String> sharedUserIds;
}
