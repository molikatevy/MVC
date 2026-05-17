package controller;

import dto.EmployeeCreateRequest;
import dto.EmployeeResponse;
import exception.EmployeeException;
//import exceptions.EmployeeException;
import service.EmployeeService;
import view.EmployeeView;


import java.util.List;

public class EmployeeController {

    private final EmployeeView view;
    private final EmployeeService service;

    public EmployeeController(EmployeeView view, EmployeeService service) {
        this.view = view;
        this.service = service;
    }

    public void create() {

        EmployeeCreateRequest request = view.createEmployee();

        EmployeeResponse response = service.createEmployee(request);

        view.displayEmployeeResponse(response, "Created Employee");

    }

    public void update() {
        try {
            Long id = view.inputId();
            EmployeeCreateRequest request = view.updateEmployee(); // You'll need to add this to EmployeeView
            EmployeeResponse response = service.updateEmployee(id, request);
            view.displayEmployeeResponse(response, "Updated Employee");
        } catch (EmployeeException e) {
            throw new RuntimeException(e);
        }
    }

    public void getAll() {

        List<EmployeeResponse> responseList = service.getAllEmployees();

        view.displayTableEmployee(responseList);

    }

    public void getById() {
        Long id = view.inputId();

        EmployeeResponse response = service.getEmployeeById(id);

        view.displayEmployeeResponse(response, "Employee Details");
    }

    public void delete() {
        Long id = view.inputId();
        service.deleteEmployee(id);
        System.out.println("Employee with ID " + id + " deleted successfully.");
    }

    public void start() {
        while (true) {
            int option = view.showMenuAndGetOption();
            if (option == 0) {
                System.out.println("!! Exiting...");
                System.exit(0);
            }
            switch (option) {
                case 1 -> {
                    try {
                        create();
                    }catch (EmployeeException e){
                        System.out.println("Error Creating Employee:" +e.getMessage());
                    }
                }
                case 2 ->{
                    try {
                        update();
                    } catch (EmployeeException e) {
                        System.out.println("Error Updating Employee: " + e.getMessage());
                    }
                }
                case 3 -> {
                    try {
                        getAll();
                    } catch (EmployeeException e) {
                        System.out.println("Error Fetching Employees: " + e.getMessage());
                    }
                }
                case 4 -> {
                    try {
                        getById();
                    } catch (EmployeeException e) {
                        System.out.println("Info: " + e.getMessage());
                    }
                }
                case 5 ->  {
                    try {
                        delete();
                    } catch (EmployeeException e) {
                        System.out.println("Error deleting Employee: " + e.getMessage());
                    }
                }
                default -> System.out.println("! Invalid Option.");
            }
        }
    }

}
