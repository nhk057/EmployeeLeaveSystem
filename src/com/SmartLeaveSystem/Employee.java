package com.SmartLeaveSystem;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Employee implements Serializable {
    private int id; 
    private String name; 
    private List<String> roles; 
    private int leaveBalance;
    public static final String FILE_NAME = "employees.txt";

    public static void saveToFile (List<Employee> employeeList) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Employee emp: employeeList) {
                writer.write(emp.toCSV());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<Employee> loadFromFile () {
        List<Employee> employees = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String parts[] = line.split(",");
                if (parts.length >= 4) {
                    int id = Integer.parseInt(parts[0]);
                    String name = parts[1];
                    List<String> roles = new ArrayList<>();
                    String[] roleArray = parts[2].split(";");
                    for (String role : roleArray) {
                        roles.add(role);
                    }
                    int leaveBalance = Integer.parseInt(parts[3]);
                    employees.add(new Employee(id, name, roles, leaveBalance));
                }
            } 
        } catch (IOException e) {
                e.printStackTrace();
            }

        return employees;
    }

    public String toCSV() {
        String rolesString = String.join(";", this.roles);
        return this.id + "," + this.name + "," + rolesString + "," + this.leaveBalance;
    }

    public Employee(int id, String name, List<String> roles, int leaveBalance) {
         this.id = id;
         this.name = name;
         this.roles = roles;
         this.leaveBalance = leaveBalance;
    }

    public int getId() {
            return id;
         }

    public String getName() {
            return name;
         }

    public List<String> getRole() {
        return roles;
    }

    public int getLeaveBalance() {
        return leaveBalance;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setRole(List<String> roles) {
        this.roles = roles;
    }

    public void setLeaveBalance(int leaveBalance) {
        this.leaveBalance = leaveBalance;
    }

    public void deductLeave(int days) {
        this.leaveBalance -= days;
    }

    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }

    public boolean hasSoDConflict() {
        return hasRole("Approver") && hasRole("Processor");
    }

    // Additional reporting methods
    public boolean hasLowLeaveBalance() {
        return leaveBalance <= 5;
    }

    public boolean hasCriticalLeaveBalance() {
        return leaveBalance <= 0;
    }

    public String getLeaveBalanceStatus() {
        if (hasCriticalLeaveBalance()) {
            return "CRITICAL";
        } else if (hasLowLeaveBalance()) {
            return "LOW";
        } else if (leaveBalance <= 10) {
            return "MODERATE";
        } else {
            return "GOOD";
        }
    }

    public String getRolesAsString() {
        return roles != null ? String.join(", ", roles) : "No roles assigned";
    }

    public int getRoleCount() {
        return roles != null ? roles.size() : 0;
    }

    @Override //TO String method
    public String toString() {
        return "Employee [id=" + id + ", name=" + name + ", roles=" + roles + ", leaveBalance=" + leaveBalance + "]";
    }
}