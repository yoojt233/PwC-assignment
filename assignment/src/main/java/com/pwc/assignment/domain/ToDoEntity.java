package com.pwc.assignment.domain;

import com.pwc.assignment.dto.ToDoCreateDto;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.DynamicUpdate;
import org.hibernate.annotations.SQLRestriction;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SQLRestriction("deleted_at IS NULL")
@DynamicUpdate
@Table(name = "todo_list")
public class ToDoEntity {

    // Columns
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    //    @Lob
    @Column(length = 1000)
    private String content;

    @Column(nullable = false)
    private boolean completed = false;

    @CreationTimestamp
    @Column(updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Column
    private LocalDate dueDate;

    @Column
    private Integer priority;

    @Column
    private LocalDateTime deletedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private UserEntity owner;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            joinColumns = @JoinColumn(name = "todo_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @BatchSize(size = 100)
    private Set<TagEntity> tags = new HashSet<>();

    @OneToMany(mappedBy = "todo", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 100)
    private Set<SharedToDoEntity> shared = new HashSet<>();

    public ToDoEntity(ToDoCreateDto dto, UserEntity user) {
        this.title = dto.getTitle();
        this.content = dto.getContent();
        this.dueDate = dto.getDueDate();
        this.priority = dto.getPriority();
        this.owner = user;
    }

    public void updateTitle(String title) {
        this.title = title;
    }

    public void updateContent(String content) {
        this.content = content;
    }

    public void updateDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public void updatePriority(Integer priority) {
        this.priority = priority;
    }

    public void updateTags(Set<TagEntity> tags) {
        this.tags = tags;
    }

    public void completeToDo() {
        this.completed = !this.completed;
    }

    public void deleteToDo() {
        this.deletedAt = LocalDateTime.now();
    }
}
