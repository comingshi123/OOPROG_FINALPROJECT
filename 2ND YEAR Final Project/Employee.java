import java.util.ArrayList;

public class Employee {
    String id, name, jobTitle, phone;

    static ArrayList<Employee> employees = new ArrayList<>();

    public Employee(String id, String name, String jobTitle, String phone) {
        this.id = id;
        this.name = name;
        this.jobTitle = jobTitle;
        this.phone = phone;
    }

    public String toString() {
        return id + " | " + name + " | " + jobTitle + " | " + phone;
    }
}
