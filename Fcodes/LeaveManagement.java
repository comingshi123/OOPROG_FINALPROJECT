import java.util.ArrayList;

public class LeaveManagement {
    public static final String[] LEAVE_TYPES =
            {"Vacation Leave", "Sick Leave", "Emergency Leave", "Maternity/Paternity Leave"};

    // One shared copy that every screen uses
    public static LeaveManagement shared = new LeaveManagement();

    private ArrayList<LeaveRequest> leaveRequests = new ArrayList<>();
    private ArrayList<AttendanceRecord> attendanceRecords = new ArrayList<>();

    public ArrayList<LeaveRequest> getLeaveRequests() { 
        return leaveRequests; 
    }
    public ArrayList<AttendanceRecord> getAttendanceRecords() { 
        return attendanceRecords; 
    }

    // Looks for an employee in Employee.employees (returns null if not found)
    public Employee findEmployee(String id) {
        for (Employee e : Employee.employees) {
            if (e.id.equalsIgnoreCase(id)) {
                return e;
            }
        }
        return null;
    }

    public String getEmployeeName(String id) {
        Employee e = findEmployee(id);
        if (e == null) {
            return "(deleted)";
        }
        return e.name;
    }

    public int getLeaveBalance(String id) {
        Employee e = findEmployee(id);
        if (e == null) {
            return 0;
        }
        return e.leaveBalance;
    }

    // Submits a leave request. Returns null if it worked, or an error message if not.
    public String submitLeaveRequest(String employeeId, String leaveType,
                                     String start, String end, String reason) {
        Employee emp = findEmployee(employeeId);
        if (emp == null) {
            return "Employee does not exist.";
        }
        try {
            if (leaveType == null || !java.util.Arrays.asList(LEAVE_TYPES).contains(leaveType)) {
                throw new InvalidLeaveRequestException("Please select a valid leave type.");
            }
            if (!LeaveRequest.isValidDate(start) || !LeaveRequest.isValidDate(end)) {
                throw new InvalidLeaveRequestException("Please enter dates as yyyy-MM-dd, for example 2026-12-28.");
            }
            if (end.compareTo(start) < 0) {
                throw new InvalidLeaveRequestException("End date cannot be before the start date.");
            }
            if (reason == null || reason.trim().isEmpty()) {
                throw new InvalidLeaveRequestException("Please enter a reason.");
            }
        } catch (InvalidLeaveRequestException ex) {
            return ex.getMessage();
        } catch (RuntimeException ex) {
            return "The leave request contains invalid information. Please check your entries.";
        }

        // Do not allow overlapping leave (rejected requests do not count)
        for (LeaveRequest r : leaveRequests) {
            boolean sameEmployee = r.getEmployeeId().equalsIgnoreCase(emp.id);
            boolean notRejected = !r.getLeaveStatus().equals("Rejected");
            boolean overlaps = start.compareTo(r.getEndDate()) <= 0
                    && end.compareTo(r.getStartDate()) >= 0;
            if (sameEmployee && notRejected && overlaps) {
                return emp.name + " already has a leave request on those dates.";
            }
        }

        leaveRequests.add(new LeaveRequest(emp.id, leaveType, start, end, reason.trim()));
        return null;
    }

    public void displayAllLeaveRequests() {
        if (leaveRequests.isEmpty()) {
            System.out.println("No leave requests submitted.");
        }
        for (LeaveRequest r : leaveRequests) {
            System.out.println(r);
        }
    }

    public LeaveRequest findRequest(int requestId) {
        for (LeaveRequest r : leaveRequests) {
            if (r.getRequestId() == requestId) {
                return r;
            }
        }
        return null;
    }

    // Approves a request and deducts the days. Returns null if it worked, or an error message.
    public String approveLeaveRequest(int requestId) {
        if (!Session.isAdmin()) 
            return "Only an admin can approve leave requests.";
        LeaveRequest r = findRequest(requestId);
        if (r == null) {
            return "Request not found.";
        }
        if (!r.getLeaveStatus().equals("Pending")) {
            return "This request is already " + r.getLeaveStatus() + ".";
        }
        Employee emp = findEmployee(r.getEmployeeId());
        if (emp == null) {
            return "That employee no longer exists.";
        }
        int days;
        try {
            days = r.getNumberOfDays();
        } catch (java.time.DateTimeException | NullPointerException ex) {
            return "This leave request has an invalid date and cannot be approved.";
        }
        if (days > emp.leaveBalance) {
            return "Not enough leave balance. Needs " + days + " day(s) but only "
                    + emp.leaveBalance + " left.";
        }

        emp.leaveBalance = emp.leaveBalance - days;
        r.updateStatus("Approved");
        return null;
    }

    // Rejects a request. Returns null if it worked, or an error message.
    public String rejectLeaveRequest(int requestId) {
        if (!Session.isAdmin()) return "Only an admin can reject leave requests.";
        LeaveRequest r = findRequest(requestId);
        if (r == null) {
            return "Request not found.";
        }
        if (!r.getLeaveStatus().equals("Pending")) {
            return "This request is already " + r.getLeaveStatus() + ".";
        }
        r.updateStatus("Rejected");
        return null;
    }

    public void displayLeaveBalance(String employeeId) {
        System.out.println(getEmployeeName(employeeId) + " has "
                + getLeaveBalance(employeeId) + " leave day(s) remaining.");
    }

    // Saves attendance. A second entry for the same employee and date replaces the first.
    public String addAttendance(String employeeId, String date, String status) {
        Employee emp = findEmployee(employeeId);
        if (emp == null) {
            return "Employee does not exist.";
        }
        if (!LeaveRequest.isValidDate(date)) {
            return "Please enter the date as yyyy-MM-dd.";
        }
        if (!java.util.Arrays.asList("Present", "Late", "Absent").contains(status)) {
            return "Please select a valid attendance status.";
        }
        for (int i = 0; i < attendanceRecords.size(); i++) {
            AttendanceRecord a = attendanceRecords.get(i);
            if (a.employeeId.equalsIgnoreCase(emp.id) && a.date.equals(date)) {
                attendanceRecords.remove(i);
                break;
            }
        }
        attendanceRecords.add(new AttendanceRecord(emp.id, date, status));
        return null;
    }
}
