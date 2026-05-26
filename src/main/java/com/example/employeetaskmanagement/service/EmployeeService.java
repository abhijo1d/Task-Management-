package com.example.employeetaskmanagement.service;

import com.example.employeetaskmanagement.dto.EmployeeRequest;
import com.example.employeetaskmanagement.dto.EmployeeResponse;
import com.example.employeetaskmanagement.dto.PageResponse;
import com.example.employeetaskmanagement.exception.BusinessException;
import com.example.employeetaskmanagement.exception.ResourceNotFoundException;
import com.example.employeetaskmanagement.model.Department;
import com.example.employeetaskmanagement.model.Employee;
import com.example.employeetaskmanagement.repository.EmployeeRepository;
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
public class EmployeeService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "firstName", "lastName", "email", "jobTitle");

    private final EmployeeRepository employeeRepository;
    private final TaskRepository taskRepository;
    private final DepartmentService departmentService;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            TaskRepository taskRepository,
            DepartmentService departmentService
    ) {
        this.employeeRepository = employeeRepository;
        this.taskRepository = taskRepository;
        this.departmentService = departmentService;
    }

    public EmployeeResponse createEmployee(EmployeeRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (employeeRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessException("An employee with the same email already exists");
        }

        Department department = departmentService.findDepartment(request.departmentId());

        Employee employee = new Employee();
        mapRequestToEmployee(request, employee, department);

        Employee savedEmployee = employeeRepository.save(employee);
        return toResponse(savedEmployee, 0);
    }

    @Transactional(readOnly = true)
    public PageResponse<EmployeeResponse> getEmployees(int page, int size, String sortBy, String sortDir) {
        Pageable pageable = buildPageable(page, size, sortBy, sortDir);
        Page<Employee> employeePage = employeeRepository.findAll(pageable);

        return new PageResponse<>(
                employeePage.getContent().stream()
                        .map(employee -> toResponse(employee, taskRepository.countByEmployeeId(employee.getId())))
                        .toList(),
                employeePage.getNumber(),
                employeePage.getSize(),
                employeePage.getTotalElements(),
                employeePage.getTotalPages(),
                employeePage.isLast()
        );
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = findEmployee(id);
        return toResponse(employee, taskRepository.countByEmployeeId(employee.getId()));
    }

    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = findEmployee(id);
        String normalizedEmail = request.email().trim().toLowerCase();

        if (employeeRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new BusinessException("An employee with the same email already exists");
        }

        Department department = departmentService.findDepartment(request.departmentId());
        mapRequestToEmployee(request, employee, department);

        Employee updatedEmployee = employeeRepository.save(employee);
        return toResponse(updatedEmployee, taskRepository.countByEmployeeId(updatedEmployee.getId()));
    }

    public void deleteEmployee(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee not found with ID: " + id);
        }

        if (taskRepository.existsByEmployeeId(id)) {
            throw new BusinessException("Employee cannot be deleted while tasks are assigned");
        }

        employeeRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Employee findEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with ID: " + id));
    }

    private Pageable buildPageable(int page, int size, String sortBy, String sortDir) {
        String safeSortBy = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        return PageRequest.of(page, size, Sort.by(direction, safeSortBy));
    }

    private void mapRequestToEmployee(EmployeeRequest request, Employee employee, Department department) {
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(request.email().trim().toLowerCase());
        employee.setJobTitle(request.jobTitle().trim());
        employee.setDepartment(department);
    }

    private EmployeeResponse toResponse(Employee employee, long taskCount) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getJobTitle(),
                employee.getDepartment().getId(),
                employee.getDepartment().getName(),
                taskCount
        );
    }
}
