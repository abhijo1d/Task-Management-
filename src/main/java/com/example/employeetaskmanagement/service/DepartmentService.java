package com.example.employeetaskmanagement.service;

import com.example.employeetaskmanagement.dto.DepartmentRequest;
import com.example.employeetaskmanagement.dto.DepartmentResponse;
import com.example.employeetaskmanagement.exception.BusinessException;
import com.example.employeetaskmanagement.exception.ResourceNotFoundException;
import com.example.employeetaskmanagement.model.Department;
import com.example.employeetaskmanagement.repository.DepartmentRepository;
import com.example.employeetaskmanagement.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    public DepartmentResponse createDepartment(DepartmentRequest request) {
        String departmentName = request.name().trim();
        if (departmentRepository.existsByNameIgnoreCase(departmentName)) {
            throw new BusinessException("A department with the same name already exists");
        }

        Department department = new Department(departmentName, trimToNull(request.description()));
        Department savedDepartment = departmentRepository.save(department);
        return toResponse(savedDepartment, 0);
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll()
                .stream()
                .map(department -> toResponse(department, employeeRepository.countByDepartmentId(department.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long id) {
        Department department = findDepartment(id);
        return toResponse(department, employeeRepository.countByDepartmentId(department.getId()));
    }

    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {
        Department department = findDepartment(id);
        String departmentName = request.name().trim();

        boolean nameChanged = !department.getName().equalsIgnoreCase(departmentName);
        if (nameChanged && departmentRepository.existsByNameIgnoreCase(departmentName)) {
            throw new BusinessException("A department with the same name already exists");
        }

        department.setName(departmentName);
        department.setDescription(trimToNull(request.description()));

        Department updatedDepartment = departmentRepository.save(department);
        return toResponse(updatedDepartment, employeeRepository.countByDepartmentId(updatedDepartment.getId()));
    }

    public void deleteDepartment(Long id) {
        if (!departmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Department not found with ID: " + id);
        }

        if (employeeRepository.existsByDepartmentId(id)) {
            throw new BusinessException("Department cannot be deleted while employees are still assigned to it");
        }

        departmentRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Department findDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + id));
    }

    private DepartmentResponse toResponse(Department department, long employeeCount) {
        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                department.getDescription(),
                employeeCount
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
