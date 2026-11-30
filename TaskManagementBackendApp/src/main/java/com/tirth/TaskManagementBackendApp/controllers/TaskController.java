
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
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // Create a new task
    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskRequestDTO taskRequestDTO) {
        TaskResponseDTO response = taskService.createTask(taskRequestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Update an existing task
    @PutMapping
    public ResponseEntity<TaskResponseDTO> updateTask(@Valid @RequestBody TaskUpdateRequestDTO taskUpdateRequestDTO) {
        TaskResponseDTO response = taskService.updateTask(taskUpdateRequestDTO);
        return ResponseEntity.ok(response);
    }

    // Delete a task
    @DeleteMapping
    public ResponseEntity<String> deleteTask(@RequestParam Long userId, @RequestParam Long taskId) {
        String response = taskService.deleteTask(userId, taskId);
        return ResponseEntity.ok(response);
    }

    // Get all tasks of a user
    @GetMapping
    public ResponseEntity<List<TaskResponseDTO>> getAllTasksByUserId(@RequestParam Long userId) {
        List<TaskResponseDTO> response = taskService.getAllTasksByUserId(userId);
        return ResponseEntity.ok(response);
    }

    // Get tasks by difficulty
    @GetMapping("/difficulty")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByDifficulty(@RequestParam Long userId, @RequestParam Difficulty difficulty) {
        List<TaskResponseDTO> response = taskService.getAllTasksByUserIdAndDifficulty(userId, difficulty);
        return ResponseEntity.ok(response);
    }

    // Get tasks by status
    @GetMapping("/status")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByStatus(@RequestParam Long userId, @RequestParam TaskStatus taskStatus) {
        List<TaskResponseDTO> response = taskService.getAllTasksByUserIdAndTaskStatus(userId, taskStatus);
        return ResponseEntity.ok(response);
    }
}
