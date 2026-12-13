import java.time.LocalDate;

public class LeaveRequest {
    private static int nextId = 1;

    private int requestId;
    private String employeeId;
    private String leaveType;
    private String startDate;    // written as yyyy-MM-dd
    private String endDate;      // written as yyyy-MM-dd
    private String reason;
    private String leaveStatus;

    public LeaveRequest(String employeeId, String leaveType, String startDate,
                        String endDate, String reason) {
        this.requestId = nextId;
        nextId++;
        this.employeeId = employeeId;
        this.leaveType = leaveType;
        this.startDate = startDate;
        this.endDate = endDate;
        this.reason = reason;
        this.leaveStatus = "Pending";
    }

    // Getters
    public int getRequestId() { 
        return requestId; 
    }
    public String getEmployeeId() { 
        return employeeId; 
    }
    public String getLeaveType() { 
        return leaveType; 
    }
    public String getStartDate() { 
        return startDate; 
    }
    public String getEndDate() { 
        return endDate; 

    }
    public String getReason() { 
        return reason; 
    }
    public String getLeaveStatus() { 
        return leaveStatus; 
    }

    // Setters
    public void setEmployeeId(String employeeId) { 
        this.employeeId = employeeId; 
    }
    public void setLeaveType(String leaveType) { 
        this.leaveType = leaveType; 
    }
    public void setStartDate(String startDate) { 
        this.startDate = startDate; 

    }
    public void setEndDate(String endDate) { 
        this.endDate = endDate; 

    }
    public void setReason(String reason) { 
        this.reason = reason; 

    }
    public void setLeaveStatus(String leaveStatus) { 
        this.leaveStatus = leaveStatus; 

    }

    // Changes the status (only Pending, Approved or Rejected are allowed)
    public void updateStatus(String newStatus) {
        if (newStatus.equals("Pending") || newStatus.equals("Approved") || newStatus.equals("Rejected")) {
            leaveStatus = newStatus;
        }
    }

    // Counts the days from start to end, including both days
    public int getNumberOfDays() {
        long start = LocalDate.parse(startDate).toEpochDay();
        long end = LocalDate.parse(endDate).toEpochDay();
        return (int) (end - start) + 1;
    }

    // Checks that a date is real and written as yyyy-MM-dd
    public static boolean isValidDate(String text) {
        try {
            LocalDate.parse(text);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String toString() {
        return "Request #" + requestId + " | Employee " + employeeId + " | " + leaveType
                + " | " + startDate + " to " + endDate + " | " + reason + " | " + leaveStatus;
    }
}
