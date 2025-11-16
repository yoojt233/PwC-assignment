package com.pwc.assignment.repository;

import com.pwc.assignment.domain.SharedToDoEntity;
import com.pwc.assignment.domain.ToDoEntity;
import com.pwc.assignment.domain.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SharedToDoRepository extends JpaRepository<SharedToDoEntity, Long> {
    @Modifying
    void deleteByTodoAndUser_UserIdIn(ToDoEntity todo, List<String> userIds);

    boolean existsByTodoAndUser(ToDoEntity todo, UserEntity user);
}
