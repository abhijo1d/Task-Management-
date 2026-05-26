package com.example.employeetaskmanagement.repository;

import com.example.employeetaskmanagement.model.Task;
import com.example.employeetaskmanagement.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findByStatus(TaskStatus status, Pageable pageable);

    boolean existsByEmployeeId(Long employeeId);

    long countByEmployeeId(Long employeeId);
}
