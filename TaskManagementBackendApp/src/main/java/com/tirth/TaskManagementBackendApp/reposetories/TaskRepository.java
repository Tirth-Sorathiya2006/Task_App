package com.tirth.TaskManagementBackendApp.reposetories;

import com.tirth.TaskManagementBackendApp.entity.Task;
import com.tirth.TaskManagementBackendApp.enums.Difficulty;
import com.tirth.TaskManagementBackendApp.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUserId(Long userId);
    List<Task> findByUserIdAndDifficulty(Long userId, Difficulty difficulty);
    List<Task> findByUserIdAndTaskStatus(Long userId, TaskStatus taskStatus);
}
