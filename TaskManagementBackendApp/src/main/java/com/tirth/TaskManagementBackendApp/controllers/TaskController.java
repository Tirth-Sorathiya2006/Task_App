
package com.tirth.TaskManagementBackendApp.controllers;

import com.tirth.TaskManagementBackendApp.dtos.TaskRequestDTO;
import com.tirth.TaskManagementBackendApp.dtos.TaskResponseDTO;
import com.tirth.TaskManagementBackendApp.dtos.TaskUpdateRequestDTO;
import com.tirth.TaskManagementBackendApp.enums.Difficulty;
import com.tirth.TaskManagementBackendApp.enums.TaskStatus;
import com.tirth.TaskManagementBackendApp.services.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // Create task
    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(Authentication authentication, @Valid @RequestBody TaskRequestDTO taskRequestDTO) {
        TaskResponseDTO response = taskService.createTask(authentication, taskRequestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Update task
    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponseDTO> updateTask(Authentication authentication, @PathVariable Long taskId, @Valid @RequestBody TaskUpdateRequestDTO taskUpdateRequestDTO) {
        TaskResponseDTO response = taskService.updateTask(authentication, taskId, taskUpdateRequestDTO);
        return ResponseEntity.ok(response);
    }

    // Delete task
    @DeleteMapping("/{taskId}")
    public ResponseEntity<String> deleteTask(Authentication authentication, @PathVariable Long taskId) {
        String response = taskService.deleteTask(authentication, taskId);
        return ResponseEntity.ok(response);
    }

    // Get all tasks
    @GetMapping
    public ResponseEntity<List<TaskResponseDTO>> getAllTasks(Authentication authentication) {
        return ResponseEntity.ok(taskService.getAllTasksByUser(authentication));
    }

    // Filter by difficulty
    @GetMapping("/difficulty")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByDifficulty(Authentication authentication, @RequestParam Difficulty difficulty) {
        return ResponseEntity.ok(taskService.getAllTasksByDifficulty(authentication, difficulty));
    }

    // Filter by status
    @GetMapping("/status")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByStatus(Authentication authentication, @RequestParam TaskStatus taskStatus) {
        return ResponseEntity.ok(taskService.getAllTasksByStatus(authentication, taskStatus));
    }
}