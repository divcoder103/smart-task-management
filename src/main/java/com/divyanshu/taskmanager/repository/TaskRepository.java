package com.divyanshu.taskmanager.repository;

import com.divyanshu.taskmanager.entity.Task;
import com.divyanshu.taskmanager.entity.Task.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUserId(Long userId);
    List<Task> findByUserIdAndStatus(Long userId, TaskStatus status);

    @Query("SELECT t FROM Task t WHERE t.user.id = :userId AND " +
           "(:status IS NULL OR t.status = :status)")
    List<Task> findByUserIdWithFilter(@Param("userId") Long userId,
                                      @Param("status") TaskStatus status);
}
