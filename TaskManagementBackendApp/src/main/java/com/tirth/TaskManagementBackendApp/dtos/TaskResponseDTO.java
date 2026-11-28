package com.tirth.TaskManagementBackendApp.dtos;

import com.tirth.TaskManagementBackendApp.enums.Difficulty;
import com.tirth.TaskManagementBackendApp.enums.TaskStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class TaskResponseDTO {
    private Long id;
    private String title;
    private String description;
    private Difficulty difficulty;
    private TaskStatus taskStatus;
    private Long userId;
}
