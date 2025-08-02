package com.SmartLeaveSystem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Main {
    private static List<Employee> employees = new ArrayList<>();
    private static List<LeaveRequest> leaveRequests = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);
    private static Random random = new Random();

    public static void main(String[] args) {
        System.out.println("=== SMART LEAVE MANAGEMENT SYSTEM ===\n");
        
        generateTestData();
        
        boolean running = true;
        while (running) {
            try {
                displayMenu();
                int choice = getIntInput("Enter your choice: ");
                
                switch (choice) {
                    case 1: viewAllEmployees(); break;
                    case 2: submitLeaveRequest(); break;
                    case 3: processLeaveRequest(); break;
                    case 4: checkSoDConflicts(); break;
                    case 5: saveSystemData(); break;
                    case 6: loadSystemData(); break;
                    case 0: 
                        System.out.println("Thank you for using Smart Leave Management System!");
                        running = false;
                        break;
                    default: System.out.println("Invalid choice. Please try again.\n");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage() + "\n");
                scanner.nextLine();
            }
        }
        scanner.close();
    }
    
    // Method to generate random employees to simulate employee leave system
    private static void generateTestData() {
        String[] names = {"Roger Federer", "Serena Williams", "Rafael Nadal", "Naomi Osaka", 
                        "Novak Djokovic", "Iga Swiatek", "Andy Murray", "Coco Gauff"};
        String[] roles = {"Approver", "Processor", "Viewer", "Developer", "Manager", "Engineer"};
        
        for (int i = 0; i < 8; i++) {
            List<String> empRoles = new ArrayList<>();
            for (int j = 0; j < random.nextInt(3) + 1; j++) {
                String role = roles[random.nextInt(roles.length)];
                if (!empRoles.contains(role)) empRoles.add(role);
            }
            employees.add(new Employee(101 + i, names[i], empRoles, random.nextInt(31)));
        }
        
        String[] leaveTypes = {"Vacation", "Sick", "Personal", "Emergency", "Maternity"};
        for (int i = 0; i < 6; i++) {
            Employee emp = employees.get(random.nextInt(employees.size()));
            LocalDate start = LocalDate.of(2025, 8, random.nextInt(28) + 1);
            LeaveRequest req = new LeaveRequest(emp.getId(), start, start.plusDays(random.nextInt(10) + 1), 
                                               leaveTypes[random.nextInt(leaveTypes.length)], random.nextInt(10) + 1);
            leaveRequests.add(req);
            if (random.nextBoolean()) req.approveLeave(emp);
        }
        System.out.println("Generated " + employees.size() + " employees and " + leaveRequests.size() + " requests.\n");
    }
    // Method to display the main menu options
    private static void displayMenu() {
        System.out.println("=== MAIN MENU ===");
        System.out.println("1. View All Employees\n2. Submit Leave Request\n3. Process Leave Request");
        System.out.println("4. Check SoD Conflicts\n5. Save System Data\n6. Load System Data\n0. Exit");
        System.out.println("-".repeat(20));
    }
    // Method to print all employee details and system summary
    private static void viewAllEmployees() {
        System.out.println("\n=== EMPLOYEES & SYSTEM REPORT ===");
        System.out.printf("%-4s %-15s %-20s %-8s %-12s\n", "ID", "Name", "Roles", "Balance", "Status");
        System.out.println("-".repeat(65));
        
        for (Employee emp : employees) {
            String roles = String.join(",", emp.getRole());
            if (roles.length() > 18) roles = roles.substring(0, 15) + "...";
            String status = emp.hasSoDConflict() ? "SoD Risk" : 
                           emp.getLeaveBalance() <= 0 ? "No Leave" :
                           emp.getLeaveBalance() <= 5 ? "Low Leave" : "Good";
            System.out.printf("%-4d %-15s %-20s %-8d %-12s\n", 
                             emp.getId(), emp.getName(), roles, emp.getLeaveBalance(), status);
        }
        
        printSystemSummary();
    }
    // Method to print a summary of leave and risk-related statistics
    private static void printSystemSummary() {
        int approved = 0, pending = 0, onLeave = 0, sodConflicts = 0, lowBalance = 0;
        
        for (LeaveRequest req : leaveRequests) {
            if (req.isApproved()) {
                approved++;
                if (req.isCurrentlyOnLeave()) onLeave++;
            } else pending++;
        }
        
        for (Employee emp : employees) {
            if (emp.hasSoDConflict()) sodConflicts++;
            if (emp.getLeaveBalance() <= 5 && emp.getLeaveBalance() > 0) lowBalance++;
        }
        
        System.out.println("\n=== SYSTEM SUMMARY ===");
        System.out.println("Leave Requests - Total: " + leaveRequests.size() + " | Approved: " + approved + " | Pending: " + pending);
        System.out.println("Currently on Leave: " + onLeave + " employees");
        System.out.println("Risk Flags - SoD Conflicts: " + sodConflicts + " | Low Balance: " + lowBalance);
        
        System.out.println("\n=== EMPLOYEES ON LEAVE ===");
        boolean anyOnLeave = false;
        for (LeaveRequest req : leaveRequests) {
            if (req.isCurrentlyOnLeave()) {
                Employee emp = findEmployeeById(req.getEmployeeId());
                if (emp != null) {
                    System.out.println("• " + emp.getName() + " - " + req.getType() + " (" + req.getDaysRequested() + " days)");
                    anyOnLeave = true;
                }
            }
        }
        if (!anyOnLeave) System.out.println("No employees currently on leave.");
        System.out.println();
    }
    // Method for an employee to submit a leave request
    private static void submitLeaveRequest() {
        System.out.println("\n=== SUBMIT LEAVE REQUEST ===");
        try {
            int empId = getIntInput("Enter Employee ID: ");
            Employee emp = findEmployeeById(empId);
            
            if (emp == null) {
                System.out.println("Employee not found!\n");
                return;
            }
            
            System.out.println("Employee: " + emp.getName() + " (Balance: " + emp.getLeaveBalance() + " days)");
            int days = getIntInput("Enter number of days: ");
            
            LocalDate start = LocalDate.of(2025, 8, random.nextInt(28) + 1);
            String[] types = {"Vacation", "Sick", "Personal", "Emergency"};
            String type = types[random.nextInt(types.length)];
            
            LeaveRequest request = new LeaveRequest(empId, start, start.plusDays(days - 1), type, days);
            leaveRequests.add(request);
            
            System.out.println("Request submitted: " + type + " - " + days + " days (" + start + " to " + start.plusDays(days - 1) + ")");
            if (emp.getLeaveBalance() < days) System.out.println("WARNING: Insufficient balance!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        System.out.println();
    }
    // Method to approve the next pending leave request in the system
    private static void processLeaveRequest() {
        System.out.println("\n=== PROCESS LEAVE REQUEST ===");
        
        LeaveRequest request = null;
        for (LeaveRequest req : leaveRequests) {
            if (!req.isApproved()) {
                request = req;
                break;
            }
        }
        
        if (request == null) {
            System.out.println("No pending requests.\n");
            return;
        }
        
        Employee emp = findEmployeeById(request.getEmployeeId());
        if (emp == null) {
            System.out.println("Employee not found!\n");
            return;
        }
        
        System.out.println("Processing: " + emp.getName() + " - " + request.getType() + " (" + request.getDaysRequested() + " days)");
        System.out.println("Current balance: " + emp.getLeaveBalance());
        
        request.approveLeave(emp);
        System.out.println("Result: " + (request.isApproved() ? "APPROVED" : "REJECTED"));
        System.out.println("New balance: " + emp.getLeaveBalance() + "\n");
    }
    // Prints out SoD concflicts of all employees if there is any or not
    private static void checkSoDConflicts() {
        System.out.println("\n=== SOD CONFLICTS & RISK ANALYSIS ===");
        
        System.out.println("SEPARATION OF DUTIES CONFLICTS:");
        boolean hasConflicts = false;
        for (Employee emp : employees) {
            if (emp.hasSoDConflict()) {
                System.out.println(emp.getName() + " (ID: " + emp.getId() + ") - Roles: " + emp.getRole());
                hasConflicts = true;
            }
        }
        if (!hasConflicts) System.out.println("No conflicts detected.");
        
        System.out.println("\nLEAVE BALANCE RISKS:");
        boolean hasRisks = false;
        for (Employee emp : employees) {
            if (emp.getLeaveBalance() <= 0) {
                System.out.println("CRITICAL: " + emp.getName() + " (" + emp.getLeaveBalance() + " days)");
                hasRisks = true;
            } else if (emp.getLeaveBalance() <= 5) {
                System.out.println("LOW: " + emp.getName() + " (" + emp.getLeaveBalance() + " days)");
                hasRisks = true;
            }
        }
        if (!hasRisks) System.out.println("All balances adequate.");
        
        java.util.Map<String, Integer> roleCount = new java.util.HashMap<>();
        java.util.Map<String, Integer> typeCount = new java.util.HashMap<>();
        
        for (Employee emp : employees) {
            for (String role : emp.getRole()) {
                roleCount.put(role, roleCount.getOrDefault(role, 0) + 1);
            }
        }
        
        for (LeaveRequest req : leaveRequests) {
            typeCount.put(req.getType(), typeCount.getOrDefault(req.getType(), 0) + 1);
        }
        
        System.out.println("\nROLE DISTRIBUTION:");
        roleCount.forEach((role, count) -> System.out.println(role + ": " + count));
        
        System.out.println("\nLEAVE TYPE TRENDS:");
        typeCount.forEach((type, count) -> System.out.println(type + ": " + count));
        System.out.println();
    }
    
    private static void saveSystemData() {
        System.out.println("\n=== SAVE SYSTEM DATA ===");
        try {
            Employee.saveToFile(employees);
            System.out.println("Saved " + employees.size() + " employees to " + Employee.FILE_NAME);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        System.out.println();
    }
    
    private static void loadSystemData() {
        System.out.println("\n=== LOAD SYSTEM DATA ===");
        try {
            List<Employee> loaded = Employee.loadFromFile();
            if (!loaded.isEmpty()) {
                employees = loaded;
                System.out.println("Loaded " + employees.size() + " employees");
            } else {
                System.out.println(" No data found");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        System.out.println();
    }
    // Method to find and return an employee object based on given ID
    private static Employee findEmployeeById(int id) {
        return employees.stream().filter(emp -> emp.getId() == id).findFirst().orElse(null);
    }
    // Method to safely get an integer input from user with prompt
    private static int getIntInput(String prompt) {
        System.out.print(prompt);
        try {
            while (!scanner.hasNextInt()) {
                System.out.print("Enter valid number: ");
                scanner.next();
            }
            int result = scanner.nextInt();
            scanner.nextLine();
            return result;
        } catch (Exception e) {
            scanner.nextLine();
            return 0;
        }
    }
}