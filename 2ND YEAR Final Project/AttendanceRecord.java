public class AttendanceRecord {
    public String employeeId;
    public final String date;
    public final String status;

    public AttendanceRecord(String employeeId, String date, String status) {
        this.employeeId = employeeId;
        this.date = date;
        this.status = status;
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }
}
