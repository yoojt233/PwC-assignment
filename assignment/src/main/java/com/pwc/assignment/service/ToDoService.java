package com.pwc.assignment.service;

import com.pwc.assignment.dto.SharedDto;
import com.pwc.assignment.dto.ToDoCommonUpdateDto;
import com.pwc.assignment.dto.ToDoCreateDto;
import com.pwc.assignment.response.ToDoResponse;

import java.util.List;

public interface ToDoService {
    ToDoResponse createToDo(String userId, ToDoCreateDto dto);

    ToDoResponse getToDoById(String userId, Long todoId);

    List<ToDoResponse> getToDos(String userId, Boolean completed, List<String> tags, String ownerId);

    ToDoResponse updateToDo(String userId, Long todoId, ToDoCommonUpdateDto dto);

    int shareToDo(String userId, Long todoId, SharedDto dto);

    void unshareToDo(String userId, Long todoId, SharedDto dto);

    ToDoResponse completeToDo(String userId, Long todoId);

    void deleteToDo(String userId, Long todoId);
}
