package com.pwc.assignment.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        name = "shared_todo",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "todo_user_unique",
                        columnNames = {"todo_id", "user_id"}
                )
        }
)
public class SharedToDoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "todo_id")
    private ToDoEntity todo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private UserEntity user;

    public SharedToDoEntity(ToDoEntity todo, UserEntity user) {
        this.todo = todo;
        this.user = user;
    }
}
