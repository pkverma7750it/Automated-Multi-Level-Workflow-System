package com.workflow.repository;

import com.workflow.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<TaskEntity, Long> {
    Optional<TaskEntity> findByTaskId(String taskId);
    
    List<TaskEntity> findByStatus(String status);
    
    List<TaskEntity> findByAssigneeAndStatus(String assignee, String status);
    
    @Query("SELECT t FROM TaskEntity t LEFT JOIN FETCH t.workflow WHERE t.status = 'PENDING'")
    List<TaskEntity> findAllPendingTasksWithWorkflow();
}
