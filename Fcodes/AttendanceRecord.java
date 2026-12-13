public class AttendanceRecord {
    public String employeeId;
    public final String date;
    public final String status;
    public final String clockIn;
    public final String clockOut;

    public AttendanceRecord(String employeeId, String date, String status) {
        this(employeeId, date, status, "", "");
    }

    public AttendanceRecord(String employeeId, String date, String status, String clockIn, String clockOut) {
        this.employeeId = employeeId;
        this.date = date;
        this.status = status;
        this.clockIn = clockIn == null ? "" : clockIn.trim();
        this.clockOut = clockOut == null ? "" : clockOut.trim();
    }

    public void setEmployeeId(String employeeId) {
        this.employeeId = employeeId;
    }
}
