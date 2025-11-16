package com.pwc.assignment.response;

import com.pwc.assignment.domain.TagEntity;
import com.pwc.assignment.domain.ToDoEntity;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Getter
@Setter
public class ToDoResponse {
    private final Long id;
    private final String owner;
    private final String title;
    private final String content;
    private final Integer priority;
    private final boolean completed;
    private final LocalDateTime createdAt;
    private final LocalDate dueDate;
    private final Long dday;
    private final List<String> tags;
    private final List<String> sharedUserIds;

    public ToDoResponse(ToDoEntity entity) {
        this.id = entity.getId();
        this.owner = entity.getOwner().getUserId();
        this.title = entity.getTitle();
        this.content = entity.getContent();
        this.priority = entity.getPriority();
        this.completed = entity.isCompleted();
        this.createdAt = entity.getCreatedAt();
        this.dueDate = entity.getDueDate();
        this.dday = (entity.getDueDate() == null) ? null : ChronoUnit.DAYS.between(
                LocalDate.now(), entity.getDueDate()
        );
        this.tags = entity.getTags().stream().map(TagEntity::getName).toList();
        this.sharedUserIds = entity.getShared().stream().map(it -> it.getUser().getUserId()).toList();
    }
}
