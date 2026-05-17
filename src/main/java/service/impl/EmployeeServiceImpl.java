package service.impl;

import dto.EmployeeCreateRequest;
import dto.EmployeeResponse;
import exception.EmployeeException;
import mapper.EmployeeMapper;
import model.Employee;
import repository.EmployeeRepository;
import service.EmployeeService;

import java.util.List;

public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository repository;
    private final EmployeeMapper mapper;

    public EmployeeServiceImpl(EmployeeRepository repository, EmployeeMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public EmployeeResponse createEmployee(EmployeeCreateRequest request) {
        if (request == null) {
            throw new EmployeeException("Employee request cannot be null");
        }

        Employee employee = mapper.fromEmployeeCreateRequest(request);
        Employee savedEmp = repository.save(employee);

        if (savedEmp == null || savedEmp.getId() == null) {
            throw new EmployeeException("Failed to create employee");
        }

        return mapper.toEmployeeResponse(savedEmp);
    }

    @Override
    public EmployeeResponse updateEmployee(Long id, EmployeeCreateRequest request) {
        if (id == null) {
            throw new EmployeeException("ID cannot be null");
        }

        if (!repository.existsById(id)) {
            throw new EmployeeException("Employee with ID " + id + " not found");
        }

        Employee employee = mapper.fromEmployeeCreateRequest(request);
        Employee updatedEmp = repository.update(id, employee);

        if (updatedEmp == null) {
            throw new EmployeeException("Failed to update employee with ID " + id);
        }

        return mapper.toEmployeeResponse(updatedEmp);
    }

    @Override
    public List<EmployeeResponse> getAllEmployees() {
        List<Employee> employees = repository.findAll();

        if (employees.isEmpty()) {
            throw new EmployeeException("No data yet.");
        }

        return employees.stream()
                .map(mapper::toEmployeeResponse)
                .toList();
    }

    @Override
    public EmployeeResponse getEmployeeById(Long id) {
        if (id == null) {
            throw new EmployeeException("ID cannot be null");
        }

        Employee employee = repository.findById(id);

        if (employee == null) {
            throw new EmployeeException("Employee Not Found with ID: " + id);
        }

        return mapper.toEmployeeResponse(employee);
    }

    @Override
    public void deleteEmployee(Long id) {
        if (id == null) {
            throw new EmployeeException("ID cannot be null");
        }

        if (!repository.existsById(id)) {
            throw new EmployeeException("Employee with ID " + id + " not found");
        }

        boolean deleted = repository.delete(id);

        if (!deleted) {
            throw new EmployeeException("Failed to delete employee with ID " + id);
        }
    }

}