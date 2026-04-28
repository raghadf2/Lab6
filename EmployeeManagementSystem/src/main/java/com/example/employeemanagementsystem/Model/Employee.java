package com.example.employeemanagementsystem.Model;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class Employee {

    @NotEmpty(message = "Id should not be null")
    @Size(min=2,max=8,message = "Id most be between 2 to 8 characters")
    private String id;

    @NotEmpty(message = "Name should not be null")
    @Size(min=4,max=15,message = "Name most be between 4 to 15 characters")
    @Pattern(regexp = "^[a-zA-Z]+( [a-zA-Z]+)*$",message = "" )
    private String name;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email can not be blank")
    private String email;

    @Pattern(regexp = "^05\\d{8}$", message = "Phone number should be 10 digit and start with 05")
    private String phoneNumber;

    @NotNull(message = "Age should not be null")
    @Positive(message = "Age must be positive integer")
    @Min(25)
    @Max(70)
    private int age;

    @NotEmpty(message = "Position should not null")
    @Pattern(regexp = "^(?i)(supervisor|coordinator)$")
    private String position;

    @AssertFalse
    private boolean onLeave;

    @NotNull(message = "Date should not null")
    @PastOrPresent(message = "Date should be in Past or in the Present")
    private Date hireDate;

    @NotNull(message = "Annual Leave should not be null")
    @Positive(message = "Annual Leave should be a positive number")
    private int annualLeave;
}
