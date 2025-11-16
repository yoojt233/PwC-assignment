package com.pwc.assignment.controller;

import com.pwc.assignment.dto.SharedDto;
import com.pwc.assignment.dto.ToDoCommonUpdateDto;
import com.pwc.assignment.dto.ToDoCreateDto;
import com.pwc.assignment.request.SharedRequest;
import com.pwc.assignment.request.ToDoCreateRequest;
import com.pwc.assignment.request.ToDoUpdateRequest;
import com.pwc.assignment.response.SharedResponse;
import com.pwc.assignment.response.ToDoResponse;
import com.pwc.assignment.global.security.CustomUserDetails;
import com.pwc.assignment.service.ToDoService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.util.List;

@RestController
@RequestMapping("/todo")
public class ToDoController {
    private final ToDoService toDoService;
    private final ModelMapper modelMapper;

    @Autowired
    public ToDoController(ToDoService toDoService, ModelMapper modelMapper) {
        this.toDoService = toDoService;
        this.modelMapper = modelMapper;
    }

    @PostMapping
    public ResponseEntity<ToDoResponse> createToDo(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ToDoCreateRequest request
    ) {
        ToDoCreateDto toDoCreateDto = modelMapper.map(request, ToDoCreateDto.class);
        ToDoResponse res = toDoService.createToDo(userDetails.getUsername(), toDoCreateDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ToDoResponse> getToDo(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id
    ) {
        ToDoResponse res = toDoService.getToDoById(userDetails.getUsername(), id);

        return ResponseEntity.status(HttpStatus.OK).body(res);
    }

    @GetMapping
    public ResponseEntity<List<ToDoResponse>> getToDos(
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) List<String> tags,
            @RequestParam(required = false) String ownerId,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        List<ToDoResponse> res = toDoService.getToDos(userDetails.getUsername(), completed, tags, ownerId);

        return ResponseEntity.status(HttpStatus.OK).body(res);
    }

    @PatchMapping("/{id}/update")
    public ResponseEntity<ToDoResponse> updateToDo(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody ToDoUpdateRequest request
    ) {
        ToDoCommonUpdateDto toDoCommonUpdateDto = modelMapper.map(request, ToDoCommonUpdateDto.class);
        ToDoResponse res = toDoService.updateToDo(userDetails.getUsername(), id, toDoCommonUpdateDto);

        return ResponseEntity.status(HttpStatus.OK).body(res);
    }

    @PostMapping("/{id}/share")
    public ResponseEntity<SharedResponse> addShared(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody SharedRequest request
    ) {
        SharedDto dto = modelMapper.map(request, SharedDto.class);
        int res = toDoService.shareToDo(userDetails.getUsername(), id, dto);

        return ResponseEntity.status(HttpStatus.OK).body(SharedResponse.of(res));
    }

    @DeleteMapping("/{id}/unshare")
    public ResponseEntity<Void> removeShared(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id,
            @Valid @RequestBody SharedRequest request
    ) {
        SharedDto dto = modelMapper.map(request, SharedDto.class);
        toDoService.unshareToDo(userDetails.getUsername(), id, dto);

        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<ToDoResponse> completeToDo(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id
    ) {
        ToDoResponse res = toDoService.completeToDo(userDetails.getUsername(), id);

        return ResponseEntity.status(HttpStatus.OK).body(res);
    }

    @DeleteMapping("/{id}/delete")
    public ResponseEntity<Void> deleteToDo(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long id
    ) throws AccessDeniedException {
        toDoService.deleteToDo(userDetails.getUsername(), id);

        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
