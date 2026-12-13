import java.util.ArrayList;

public class Employee {
    String id, name, jobTitle, phone, email;
    int leaveBalance = 15;
    static ArrayList<Employee> employees = new ArrayList<>();

    public Employee(String id, String name, String jobTitle, String phone) {
        this(id, name, jobTitle, phone, "");
    }

    public Employee(String id, String name, String jobTitle, String phone, String email) {
        this.id = id;
        this.name = name;
        this.jobTitle = jobTitle;
        this.phone = phone;
        this.email = email;
    }

    public String toString() {
        return id + " | " + name + " | " + jobTitle + " | " + phone;
    }
}
