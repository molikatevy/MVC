package service;

import dto.EmployeeCreateRequest;
import dto.EmployeeResponse;
import exception.EmployeeException;

import java.util.List;

public interface EmployeeService {

    EmployeeResponse createEmployee(EmployeeCreateRequest request) throws EmployeeException;

    EmployeeResponse updateEmployee(Long id, EmployeeCreateRequest request) throws EmployeeException;

    List<EmployeeResponse> getAllEmployees() throws EmployeeException;

    EmployeeResponse getEmployeeById(Long id) throws EmployeeException;

    void deleteEmployee(Long id) throws EmployeeException;

}