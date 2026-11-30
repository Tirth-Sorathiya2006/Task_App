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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    @Autowired
    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // create task
    public TaskResponseDTO createTask(TaskRequestDTO taskRequestDTO) {
        Long userId = taskRequestDTO.getUserId();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User with id " + userId + " not found!!!"));

        Task task = new Task();
        task.setTitle(taskRequestDTO.getTitle());
        task.setDescription(taskRequestDTO.getDescription());
        task.setDifficulty(taskRequestDTO.getDifficulty());
        task.setTaskStatus(taskRequestDTO.getTaskStatus());
        task.setUser(user);

        Task savedTask = taskRepository.save(task);

        TaskResponseDTO taskResponseDTO = new TaskResponseDTO();
        taskResponseDTO.setId(savedTask.getId());
        taskResponseDTO.setTitle(savedTask.getTitle());
        taskResponseDTO.setDescription(savedTask.getDescription());
        taskResponseDTO.setDifficulty(savedTask.getDifficulty());
        taskResponseDTO.setTaskStatus(savedTask.getTaskStatus());
        taskResponseDTO.setUserId(savedTask.getUser().getId());

        return taskResponseDTO;
    }

    // update task
    public TaskResponseDTO updateTask(TaskUpdateRequestDTO taskUpdateRequestDTO) {
        Long userId = taskUpdateRequestDTO.getUserId();
        Long taskId = taskUpdateRequestDTO.getId();

        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User with id " + userId + " not found!!!"));

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task with id " + taskId + " is not found!!!"));

        if (!task.getUser().getId().equals(userId)) {
            throw new UnauthorizedTaskAccessException("This task does not belong to this user!!!");
        }

        task.setTitle(taskUpdateRequestDTO.getTitle());
        task.setDescription(taskUpdateRequestDTO.getDescription());
        task.setDifficulty(taskUpdateRequestDTO.getDifficulty());
        task.setTaskStatus(taskUpdateRequestDTO.getTaskStatus());

        Task updatedTask =  taskRepository.save(task);

        TaskResponseDTO taskResponseDTO = new TaskResponseDTO();
        taskResponseDTO.setId(updatedTask.getId());
        taskResponseDTO.setTitle(updatedTask.getTitle());
        taskResponseDTO.setDescription(updatedTask.getDescription());
        taskResponseDTO.setDifficulty(updatedTask.getDifficulty());
        taskResponseDTO.setTaskStatus(updatedTask.getTaskStatus());
        taskResponseDTO.setUserId(updatedTask.getUser().getId());

        return taskResponseDTO;
    }

    // delete task
    public String deleteTask(Long userId, Long taskId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User with id " + userId + " not found!!!"));

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task with id " + taskId + " is not found!!!"));

        if (!task.getUser().getId().equals(userId)) {
            throw new UnauthorizedTaskAccessException("This task does not belong to this user!!!");
        }

        taskRepository.delete(task);

        return "Task deleted successfully!!!";
    }

    // get all tasks by user id
    public List<TaskResponseDTO> getAllTasksByUserId(Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User with id " + userId + " not found!!!"));

        List<Task> tasks = taskRepository.findByUserId(userId);
        List<TaskResponseDTO> taskResponseDTOList = new ArrayList<>();

        for (Task task : tasks) {
            TaskResponseDTO dto = new TaskResponseDTO();
            dto.setId(task.getId());
            dto.setTitle(task.getTitle());
            dto.setDescription(task.getDescription());
            dto.setDifficulty(task.getDifficulty());
            dto.setTaskStatus(task.getTaskStatus());
            dto.setUserId(task.getUser().getId());

            taskResponseDTOList.add(dto);
        }

        return taskResponseDTOList;
    }

    // get all tasks by userId and difficulty
    public List<TaskResponseDTO> getAllTasksByUserIdAndDifficulty(Long userId, Difficulty difficulty) {
        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User with id " + userId + " not found!!!"));

        List<Task> tasks = taskRepository.findByUserIdAndDifficulty(userId, difficulty);
        List<TaskResponseDTO> taskResponseDTOList = new ArrayList<>();

        for (Task task : tasks) {
            TaskResponseDTO dto = new TaskResponseDTO();
            dto.setId(task.getId());
            dto.setTitle(task.getTitle());
            dto.setDescription(task.getDescription());
            dto.setDifficulty(task.getDifficulty());
            dto.setTaskStatus(task.getTaskStatus());
            dto.setUserId(task.getUser().getId());

            taskResponseDTOList.add(dto);
        }

        return taskResponseDTOList;
    }

    // get all tasks by the userId and task status
    public List<TaskResponseDTO> getAllTasksByUserIdAndTaskStatus(Long userId, TaskStatus taskStatus) {
        userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User with id " + userId + " not found!!!"));

        List<Task> tasks = taskRepository.findByUserIdAndTaskStatus(userId, taskStatus);
        List<TaskResponseDTO> taskResponseDTOList = new ArrayList<>();

        for (Task task : tasks) {
            TaskResponseDTO dto = new TaskResponseDTO();
            dto.setId(task.getId());
            dto.setTitle(task.getTitle());
            dto.setDescription(task.getDescription());
            dto.setDifficulty(task.getDifficulty());
            dto.setTaskStatus(task.getTaskStatus());
            dto.setUserId(task.getUser().getId());

            taskResponseDTOList.add(dto);
        }

        return taskResponseDTOList;
    }
}
