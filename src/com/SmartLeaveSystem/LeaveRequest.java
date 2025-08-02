package com.SmartLeaveSystem;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class LeaveRequest {
    private int employeeId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String type; 
    private int daysRequested;
    private boolean approved;

    public LeaveRequest (int employeeId, LocalDate startDate, LocalDate endDate, String type, int daysRequested) {
        super();
        this.employeeId = employeeId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.type = type;
        this.daysRequested = daysRequested;
    }

    // getters and setters
    public int getEmployeeId() {
        return employeeId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate(){
        return endDate;
    }

    public String getType() {
        return type;
    }

    public int getDaysRequested() {
            return daysRequested;
        }

    public boolean isApproved() {
            return approved;
        }

    public void setEmployeId(int employeeId) {
            this.employeeId = employeeId;
        }

    public void setStartDate(LocalDate startDate) {
            this.startDate = startDate;
        }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }    

    public void setType(String type) {
        this.type = type;
    }

    public void setDaysRequested(int daysRequested) {
            this.daysRequested = daysRequested;
        }

    public void approveLeave(Employee employee) {
        if (employee.getLeaveBalance() >= daysRequested) {
            approved = true;
            employee.deductLeave(daysRequested);
            System.out.println("Leave Request Approved");
        }

        else {
            System.out.println("Insufficient Leave Balance");
        }
    }

    // Additional reporting methods
    public boolean isCurrentlyOnLeave() {
        LocalDate today = LocalDate.now();
        return approved && !startDate.isAfter(today) && !endDate.isBefore(today);
    }

    public boolean isUpcomingLeave(int daysAhead) {
        LocalDate today = LocalDate.now();
        LocalDate futureDate = today.plusDays(daysAhead);
        return approved && startDate.isAfter(today) && startDate.isBefore(futureDate);
    }

    public boolean isPastLeave() {
        LocalDate today = LocalDate.now();
        return approved && endDate.isBefore(today);
    }

    public boolean isPending() {
        return !approved;
    }

    public long getDaysUntilStart() {
        LocalDate today = LocalDate.now();
        return ChronoUnit.DAYS.between(today, startDate);
    }

    public long getDaysUntilEnd() {
        LocalDate today = LocalDate.now();
        return ChronoUnit.DAYS.between(today, endDate);
    }

    public String getStatus() {
        if (!approved) {
            return "PENDING";
        } else if (isCurrentlyOnLeave()) {
            return "ON LEAVE";
        } else if (isPastLeave()) {
            return "COMPLETED";
        } else {
            return "APPROVED";
        }
    }

    public boolean isLongTermLeave() {
        return daysRequested >= 14; 
    }

    public boolean isEmergencyType() {
        return type != null && (type.equalsIgnoreCase("Emergency") || 
                               type.equalsIgnoreCase("Sick") || 
                               type.equalsIgnoreCase("Medical"));
    }

    public String getFormattedDateRange() {
        return startDate + " to " + endDate;
    }

    @Override
    public String toString() {
        return "LeaveRequest [employeeId=" + employeeId + ", startDate=" + startDate + ", endDate=" + endDate + ", type="
                + type + ", daysRequested=" + daysRequested + ", approved=" + approved + "]";
    }
}