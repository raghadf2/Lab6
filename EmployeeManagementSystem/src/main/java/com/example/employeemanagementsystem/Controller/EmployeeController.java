package com.example.employeemanagementsystem.Controller;

import com.example.employeemanagementsystem.Api.ApiResponse;
import com.example.employeemanagementsystem.Model.Employee;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController {

    ArrayList<Employee> employees = new ArrayList<>();

    @GetMapping("/get")
    public ResponseEntity<?> getEmployees(){
        return ResponseEntity.status(200).body(employees);
    }

    @PostMapping("/add")
    public ResponseEntity<?> addEmployees(@RequestBody @Valid Employee employee, Errors errors){

        if(errors.hasErrors()){
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(message);
        }

        employees.add(employee);
        return ResponseEntity.status(200).body(employee);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateEmployee(@PathVariable @Valid String id,@RequestBody Employee employee,Errors errors){

        if(errors.hasErrors()){
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(message);
        }

        for(int i =0;i<employees.size();i++){
            if(employees.get(i).getId().equals(id)){
                employee.setId(id);
                employees.set(i,employee);
                return ResponseEntity.status(200).body(new ApiResponse("Employee successfully updated"));
            }
        }

        return ResponseEntity.status(404).body("Employee not found");
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteEmployee(@PathVariable String id){

        for(int i=0;i<employees.size();i++){
            if(employees.get(i).getId().equals(id)){
                employees.remove(i);
                return ResponseEntity.status(200).body(new ApiResponse("Employee successfully deleted"));
            }
        }

        return ResponseEntity.status(404).body("Employee not found");
    }

    @PutMapping("/search-position")
    public ResponseEntity<?> searchByPosition(@RequestBody @Valid Employee employee, Errors errors){

        if(errors.hasErrors()){
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(message);
        }

        String newPosition = employee.getPosition();
        List<Employee> result = new ArrayList<>();

        for(Employee e : employees){
            if(e.getPosition().equalsIgnoreCase(newPosition)){
                result.add(e);
            }
        }

        if(result.isEmpty()){
            return ResponseEntity.status(404).body(new ApiResponse("No employees found"));
        }

        return ResponseEntity.status(200).body(result);
    }

    @GetMapping("/age-Range/{minAge}/{maxAge}")
    public ResponseEntity<?> getEmployeeByAgeRange(@PathVariable int minAge,@PathVariable int maxAge){

        if(minAge <0 || maxAge <0){
            return ResponseEntity.status(400).body(new ApiResponse("Max and Min age must be positive numbers"));
        }

        if(minAge >= maxAge){
            return ResponseEntity.status(400).body(new ApiResponse("Max age must be grater than or Min value"));
        }

        List<Employee> result = new ArrayList<>();

        for(int i=0;i<employees.size();i++){
            if(employees.get(i).getAge()>= minAge && employees.get(i).getAge() <= maxAge){
                result.add(employees.get(i));
            }
        }

        return ResponseEntity.status(200).body(result);
    }

    @GetMapping("/apply-for-annual-leave/{id}")
    public ResponseEntity<?> applyForAnnualLeave(@PathVariable String id){

        for(int i=0;i<employees.size();i++){
            if(employees.get(i).getId().equals(id)){
                if(employees.get(i).isOnLeave()){
                    return ResponseEntity.status(409).body(new ApiResponse("You are already on leave"));
                }

                if(employees.get(i).getAnnualLeave() == 0){
                    return ResponseEntity.status(400).body(new ApiResponse("No annual leave remaining"));
                }

                employees.get(i).setOnLeave(true);
                employees.get(i).setAnnualLeave(employees.get(i).getAnnualLeave() -1);
                return ResponseEntity.status(200).body(new ApiResponse("Leave applied successfully"));
            }
        }

        return ResponseEntity.status(404).body(new ApiResponse("Employee  not found"));
    }

    @GetMapping("/employees-with-no-annual-leave")
    public ResponseEntity<?> getEmployeesWithNoAnnualLeave(){

        List<Employee> employeesWithNoAnnualLeave = new ArrayList<>();

        for(int i=0;i<employees.size();i++){
            if(employees.get(i).getAnnualLeave() == 0){
                employeesWithNoAnnualLeave.add(employees.get(i));
            }
        }

        return ResponseEntity.status(200).body(employeesWithNoAnnualLeave);
    }

    @PutMapping("/promote/{id}")
    public ResponseEntity<?> promoteEmployee(@PathVariable String id,@RequestBody Employee employee,Errors errors){

        if(errors.hasErrors()){
            String message = errors.getFieldError().getDefaultMessage();
            return ResponseEntity.status(400).body(new ApiResponse(message));
        }

        String requesterPosition = employee.getPosition();

        if(!requesterPosition.equalsIgnoreCase("supervisor")){
            return ResponseEntity.status(403).body(new ApiResponse("Only supervisors can promote employees"));
        }

        for(int i = 0; i < employees.size(); i++){
            if(employees.get(i).getId().equals(id)){
                if(employees.get(i).getAge() < 30){
                    return ResponseEntity.status(400).body(new ApiResponse("Employee age must be at least 30"));
                }
                if(employees.get(i).isOnLeave()){
                    return ResponseEntity.status(409).body(new ApiResponse("Employee is currently on leave"));
                }

                employees.get(i).setPosition("supervisor");

                return ResponseEntity.status(200).body(new ApiResponse("Employee promoted successfully"));
            }
        }

        return ResponseEntity.status(404).body(new ApiResponse("Employee not found"));
    }
}
