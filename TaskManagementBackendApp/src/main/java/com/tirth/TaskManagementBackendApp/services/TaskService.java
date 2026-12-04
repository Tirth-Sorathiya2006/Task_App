package com.tirth.TaskManagementBackendApp.services;

import com.tirth.TaskManagementBackendApp.dtos.TaskRequestDTO;
import com.tirth.TaskManagementBackendApp.dtos.TaskResponseDTO;
import com.tirth.TaskManagementBackendApp.dtos.TaskUpdateRequestDTO;
import com.tirth.TaskManagementBackendApp.entity.Task;
import com.tirth.TaskManagementBackendApp.entity.User;
import com.tirth.TaskManagementBackendApp.enums.Difficulty;
import com.tirth.TaskManagementBackendApp.enums.TaskStatus;
import com.tirth.TaskManagementBackendApp.exceptions.TaskNotFoundException;
import com.tirth.TaskManagementBackendApp.exceptions.UnauthorizedTaskAccessException;
import com.tirth.TaskManagementBackendApp.exceptions.UserNotFoundException;
import com.tirth.TaskManagementBackendApp.reposetories.TaskRepository;
import com.tirth.TaskManagementBackendApp.reposetories.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // create task
    public TaskResponseDTO createTask(Authentication authentication, TaskRequestDTO taskRequestDTO) {
        User user = getAuthenticatedUser(authentication);

        Task task = new Task();
        task.setTitle(taskRequestDTO.getTitle());
        task.setDescription(taskRequestDTO.getDescription());
        task.setDifficulty(taskRequestDTO.getDifficulty());
        task.setTaskStatus(taskRequestDTO.getTaskStatus());
        task.setUser(user);

        Task savedTask = taskRepository.save(task);
        return taskToTaskResponseDTO(savedTask);
    }

    // update task
    public TaskResponseDTO updateTask(Authentication authentication, Long taskId, TaskUpdateRequestDTO taskUpdateRequestDTO) {
        User user = getAuthenticatedUser(authentication);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task with id " + taskId + " is not found!!!"));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedTaskAccessException("This task does not belong to this user!!!");
        }

        task.setTitle(taskUpdateRequestDTO.getTitle());
        task.setDescription(taskUpdateRequestDTO.getDescription());
        task.setDifficulty(taskUpdateRequestDTO.getDifficulty());
        task.setTaskStatus(taskUpdateRequestDTO.getTaskStatus());

        Task updatedTask =  taskRepository.save(task);
        return taskToTaskResponseDTO(updatedTask);
    }

    // delete task
    public String deleteTask(Authentication authentication, Long taskId) {
        User user = getAuthenticatedUser(authentication);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task with id " + taskId + " is not found!!!"));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedTaskAccessException("This task does not belong to this user!!!");
        }

        taskRepository.delete(task);

        return "Task deleted successfully!!!";
    }

    // get all tasks by user id
    public List<TaskResponseDTO> getAllTasksByUser(Authentication authentication) {
        User user = getAuthenticatedUser(authentication);
        List<Task> tasks = taskRepository.findByUserId(user.getId());

        return tasks.stream().map(TaskService::taskToTaskResponseDTO).toList();
    }

    // get all tasks by userId and difficulty
    public List<TaskResponseDTO> getAllTasksByDifficulty(Authentication authentication, Difficulty difficulty) {
        User user = getAuthenticatedUser(authentication);
        List<Task> tasks = taskRepository.findByUserIdAndDifficulty(user.getId(), difficulty);

        return tasks.stream().map(TaskService::taskToTaskResponseDTO).toList();
    }

    // get all tasks by the userId and task status
    public List<TaskResponseDTO> getAllTasksByStatus(Authentication authentication, TaskStatus taskStatus) {
        User user = getAuthenticatedUser(authentication);
        List<Task> tasks = taskRepository.findByUserIdAndTaskStatus(user.getId(), taskStatus);

        return tasks.stream().map(TaskService::taskToTaskResponseDTO).toList();
    }

    // Task -> TaskResponseDTO mapper method
    private static TaskResponseDTO taskToTaskResponseDTO(Task task) {
        TaskResponseDTO dto = new TaskResponseDTO();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setDifficulty(task.getDifficulty());
        dto.setTaskStatus(task.getTaskStatus());
        dto.setUserId(task.getUser().getId());

        return dto;
    }

    private User getAuthenticatedUser(Authentication authentication) {
        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User with " + email + " not found!!!"));
    }
}
