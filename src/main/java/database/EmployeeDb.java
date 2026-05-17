package database;

import model.Employee;

import java.util.ArrayList;
import java.util.List;

public class EmployeeDb {

    private final List<Employee> employees;

    public EmployeeDb() {
        employees = new ArrayList<>();
    }

    public List<Employee> data() {
        return employees;
    }

}
