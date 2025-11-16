package com.pwc.assignment.service.impl;

import com.pwc.assignment.domain.SharedToDoEntity;
import com.pwc.assignment.domain.TagEntity;
import com.pwc.assignment.domain.ToDoEntity;
import com.pwc.assignment.domain.UserEntity;
import com.pwc.assignment.dto.SharedDto;
import com.pwc.assignment.dto.ToDoCommonUpdateDto;
import com.pwc.assignment.dto.ToDoCreateDto;
import com.pwc.assignment.repository.SharedToDoRepository;
import com.pwc.assignment.repository.ToDoRepository;
import com.pwc.assignment.repository.UserRepository;
import com.pwc.assignment.repository.spec.ToDoSpecification;
import com.pwc.assignment.response.ToDoResponse;
import com.pwc.assignment.service.TagService;
import com.pwc.assignment.service.ToDoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ToDoServiceImpl implements ToDoService {
    private final ToDoRepository toDoRepository;
    private final UserRepository userRepository;
    private final TagService tagService;
    private final SharedToDoRepository sharedToDoRepository;

    @Autowired
    public ToDoServiceImpl(
            ToDoRepository toDoRepository,
            UserRepository userRepository,
            TagService tagService,
            SharedToDoRepository sharedToDoRepository
    ) {
        this.toDoRepository = toDoRepository;
        this.userRepository = userRepository;
        this.tagService = tagService;
        this.sharedToDoRepository = sharedToDoRepository;
    }

    @Override
    @Transactional
    public ToDoResponse createToDo(String userId, ToDoCreateDto dto) {
        UserEntity user = userRepository.findByUserId(userId);
        Set<TagEntity> tags = tagService.findOrCreateTags(dto.getTags());

        ToDoEntity entity = new ToDoEntity(dto, user);
        entity.updateTags(tags);

        ToDoEntity res = toDoRepository.save(entity);

        List<SharedToDoEntity> newShared = shareWithUsers(res, dto.getSharedUserIds());
        sharedToDoRepository.saveAll(newShared);
        res.getShared().addAll(newShared);

        return new ToDoResponse(res);
    }

    @Override
    @Transactional(readOnly = true)
    public ToDoResponse getToDoById(String userId, Long todoId) {
        ToDoEntity toDoEntity = findToDoById(todoId);
        UserEntity userEntity = userRepository.findByUserId(userId);

        if (!isOwner(toDoEntity, userId) && !isSharedWith(toDoEntity, userEntity))
            throw new AccessDeniedException("Error : Permission Denied");

        return new ToDoResponse(toDoEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ToDoResponse> getToDos(String userId, Boolean completed, List<String> tagNames, String ownerId) {
        UserEntity user = userRepository.findByUserId(userId);
        Specification<ToDoEntity> spec = ToDoSpecification.getBoundary(user);

        if (completed != null) spec = spec.and(ToDoSpecification.isCompleted(completed));
        if (tagNames != null && !tagNames.isEmpty()) spec = spec.and(ToDoSpecification.hasTags(tagNames));
        if (ownerId != null) spec = spec.and(ToDoSpecification.ownedByUserId(ownerId));

        List<ToDoEntity> res = toDoRepository.findAll(spec);

        return res.stream().map(ToDoResponse::new).toList();
    }

    @Override
    @Transactional
    public ToDoResponse updateToDo(String userId, Long todoId, ToDoCommonUpdateDto dto) {
        ToDoEntity entity = findToDoAndCheckOwner(userId, todoId);

        if (dto.getTitle() != null) entity.updateTitle(dto.getTitle());
        if (dto.getContent() != null) entity.updateContent(dto.getContent());
        if (dto.getDueDate() != null) entity.updateDueDate(dto.getDueDate());
        if (dto.getPriority() != null) entity.updatePriority(dto.getPriority());
        if (dto.getTagNames() != null) {
            Set<TagEntity> newTags = tagService.findOrCreateTags(dto.getTagNames());
            entity.updateTags(newTags);
        }

        return new ToDoResponse(entity);
    }

    @Override
    @Transactional
    public int shareToDo(String userId, Long todoId, SharedDto dto) {
        ToDoEntity toDoEntity = findToDoAndCheckOwner(userId, todoId);
        List<SharedToDoEntity> newShared = shareWithUsers(toDoEntity, dto.getUserIds());

        sharedToDoRepository.saveAll(newShared);

        return newShared.size();
    }

    @Override
    @Transactional
    public void unshareToDo(String userId, Long todoId, SharedDto dto) {
        ToDoEntity toDoEntity = findToDoAndCheckOwner(userId, todoId);

        sharedToDoRepository.deleteByTodoAndUser_UserIdIn(toDoEntity, dto.getUserIds());
    }

    @Override
    @Transactional
    public ToDoResponse completeToDo(String userId, Long todoId) {
        ToDoEntity entity = findToDoAndCheckOwner(userId, todoId);

        entity.completeToDo();

        return new ToDoResponse(entity);
    }

    @Override
    @Transactional
    public void deleteToDo(String userId, Long todoId) {
        ToDoEntity entity = findToDoAndCheckOwner(userId, todoId);

        entity.deleteToDo();
    }

    @Transactional
    private List<SharedToDoEntity> shareWithUsers(ToDoEntity todo, List<String> userIds) {
        if (userIds == null || userIds.isEmpty()) return Collections.emptyList();

        List<UserEntity> userEntities = userRepository.findByUserIdIn(userIds);
        if (userIds.size() != userEntities.size()) throw new RuntimeException("Error : Found Invalid Users.");

        Set<String> existSharedUserIds = todo.getShared().stream()
                .map(it -> it.getUser().getUserId()).collect(Collectors.toSet());

        return userEntities.stream()
                .filter(u -> !existSharedUserIds.contains(u))
                .map(u -> new SharedToDoEntity(todo, u))
                .toList();
    }

    @Transactional(readOnly = true)
    private ToDoEntity findToDoAndCheckOwner(String userId, Long todoId) {
        ToDoEntity entity = findToDoById(todoId);

        if (!entity.getOwner().getUserId().equals(userId))
            throw new AccessDeniedException("Error : Permission Denied.");

        return entity;
    }

    @Transactional(readOnly = true)
    private ToDoEntity findToDoById(Long todoId) {
        return toDoRepository.findById(todoId).orElseThrow(() -> new RuntimeException("Error : ToDo Not Found. " + todoId));
    }

    private boolean isOwner(ToDoEntity todo, String userId) {
        return todo.getOwner().getUserId().equals(userId);
    }

    private boolean isSharedWith(ToDoEntity todo, UserEntity user) {
        return sharedToDoRepository.existsByTodoAndUser(todo, user);
    }
}
