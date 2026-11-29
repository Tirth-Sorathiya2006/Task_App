package com.tirth.TaskManagementBackendApp.reposetories;

import com.tirth.TaskManagementBackendApp.entity.Task;
import com.tirth.TaskManagementBackendApp.entity.User;
import com.tirth.TaskManagementBackendApp.enums.Difficulty;
import com.tirth.TaskManagementBackendApp.enums.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUserId(Long userId);
    List<Task> findByUserIdAndDifficulty(Long userId, Difficulty difficulty);
    List<Task> findByUserIdAndTaskStatus(Long userId, TaskStatus taskStatus);

    @Modifying
    @Query("DELETE FROM Task t WHERE t.user = :user")
    void deleteAllByUser(@Param("user") User user);
}
