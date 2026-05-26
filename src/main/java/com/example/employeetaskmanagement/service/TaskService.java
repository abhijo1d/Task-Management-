package com.example.employeetaskmanagement.service;

import com.example.employeetaskmanagement.dto.PageResponse;
import com.example.employeetaskmanagement.dto.TaskRequest;
import com.example.employeetaskmanagement.dto.TaskResponse;
import com.example.employeetaskmanagement.exception.ResourceNotFoundException;
import com.example.employeetaskmanagement.model.Employee;
import com.example.employeetaskmanagement.model.Task;
import com.example.employeetaskmanagement.model.TaskStatus;
import com.example.employeetaskmanagement.repository.TaskRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@Transactional
public class TaskService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "title", "status", "priority", "dueDate", "createdAt");

    private final TaskRepository taskRepository;
    private final EmployeeService employeeService;

    public TaskService(TaskRepository taskRepository, EmployeeService employeeService) {
        this.taskRepository = taskRepository;
        this.employeeService = employeeService;
    }

    public TaskResponse createTask(TaskRequest request) {
        Task task = new Task();
        mapRequestToTask(request, task);
        Task savedTask = taskRepository.save(task);
        return toResponse(savedTask);
    }

    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> getTasks(TaskStatus status, int page, int size, String sortBy, String sortDir) {
        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        Page<Task> taskPage = status == null
                ? taskRepository.findAll(pageable)
                : taskRepository.findByStatus(status, pageable);

        return new PageResponse<>(
                taskPage.getContent().stream().map(this::toResponse).toList(),
                taskPage.getNumber(),
                taskPage.getSize(),
                taskPage.getTotalElements(),
                taskPage.getTotalPages(),
                taskPage.isLast()
        );
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        return toResponse(findTask(id));
    }

    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task task = findTask(id);
        mapRequestToTask(request, task);
        Task updatedTask = taskRepository.save(task);
        return toResponse(updatedTask);
    }

    public TaskResponse assignTask(Long taskId, Long employeeId) {
        Task task = findTask(taskId);
        Employee employee = employeeService.findEmployee(employeeId);
        task.setEmployee(employee);
        Task updatedTask = taskRepository.save(task);
        return toResponse(updatedTask);
    }

    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task not found with ID: " + id);
        }
        taskRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Task findTask(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with ID: " + id));
    }

    private void mapRequestToTask(TaskRequest request, Task task) {
        task.setTitle(request.title().trim());
        task.setDescription(trimToNull(request.description()));
        task.setStatus(request.status());
        task.setPriority(request.priority().trim().toUpperCase());
        task.setDueDate(request.dueDate());

        if (request.employeeId() != null) {
            task.setEmployee(employeeService.findEmployee(request.employeeId()));
        } else {
            task.setEmployee(null);
        }
    }

    private PageRequest buildPageable(int page, int size, String sortBy, String sortDir) {
        String safeSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(page, size, Sort.by(direction, safeSortBy));
    }

    private TaskResponse toResponse(Task task) {
        Long employeeId = null;
        String employeeName = null;
        Long departmentId = null;

        if (task.getEmployee() != null) {
            employeeId = task.getEmployee().getId();
            employeeName = task.getEmployee().getFirstName() + " " + task.getEmployee().getLastName();
            departmentId = task.getEmployee().getDepartment().getId();
        }

        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                employeeId,
                employeeName,
                departmentId,
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
